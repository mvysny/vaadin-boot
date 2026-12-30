#!/usr/bin/env ruby
# frozen_string_literal: true

require_relative 'myproc'

require 'net/http'
require 'uri'

# The port the apps listen on. They read SERVER_PORT too, and inherit it from this script.
PORT = Integer(ENV.fetch('SERVER_PORT', '8080'))
BASE_URL = "http://localhost:#{PORT}"

# Sends HTTP GET from given URL. Raises an exception if anything is off.
def wget(url)
  uri = URI(url)
  response = Net::HTTP.get_response(uri)
  raise "#{url} failed: #{response.body}" unless response.code == '200'

  response.body
end

require 'fileutils'

# Resolve the project root relative to this script's location, not the CWD, so
# the script can be invoked from anywhere.
FileUtils.cd File.expand_path('..', __dir__)
# Clean everything from any previous tests, to start at a known state.
exec './gradlew clean --no-daemon --info'

# Builds `project`, untars the runnable Vaadin-Boot archive and calls `block`.
def build_and_unzip(project, &block)
  unless File.directory? "#{project}/build"
    exec "./gradlew #{project}:build -Pvaadin.productionMode -x test --no-daemon --info"
  end
  FileUtils.cd "#{project}/build/distributions" do
    dir = Dir.glob("#{project}-*").find { |d| File.directory? d }
    exec 'tar xvf *.tar' if dir.nil?
    dir = Dir.glob("#{project}-*").find { |d| File.directory? d }
    raise "#{FileUtils.pwd}: tar archive didn't contain the app" if dir.nil?

    FileUtils.cd "#{dir}/bin" do
      block.call
    end
  end
end

# Builds `project`, untars the runnable Vaadin-Boot archive, runs the app and calls `block`.
def build_and_run(project, &block)
  build_and_unzip(project) do
    puts "#{project}: starting"
    p = MyProc.start("./#{project}")
    begin
      puts "#{project}: Started. Waiting 4 seconds to fully boot up"
      sleep 4
      raise 'Not running!' unless p.running?

      puts "#{project}: App is still up"
      block.call(p)
    rescue StandardError => e
      puts p.output
      raise e
    ensure
      p.close
    end
  end
end

# Raises if the app logged an ERROR: a shutdown that logs one, such as `stop() failed`,
# is not clean even though the process exits.
def raise_on_error_log(proc)
  errors = proc.output.lines.grep(/ ERROR /)
  raise "The app logged errors:\n#{errors.join}" unless errors.empty?
end

# Tests a project `project` {String} folder name.
def test_project(project, &block)
  # Happy test path: tests that the app runs and can be stopped via Enter
  build_and_run(project) do |p|
    puts "#{project}: Checking that Vaadin is up at #{BASE_URL}"
    body = wget(BASE_URL)
    raise 'Not a Vaadin index.ts' unless body.include? 'window.Vaadin'

    puts "#{project}: #{BASE_URL}: OK"

    # Any optional additional testing
    block&.call

    # All's good. Now test that the app dies when Enter is pressed.
    puts "#{project}: stopping via Enter"
    p.stdin.puts # sends Enter, VaadinBoot should quit gracefully
    p.await_shutdown
    raise_on_error_log(p)
  end

  # Test that the app can be stopped via Ctrl+C
  build_and_run(project) do |p|
    # All's good. Now test that the app dies when CTRL+C is pressed.
    puts "#{project}: Stopping via CTRL+C"
    p.ctrl_c
    p.await_shutdown
    raise_on_error_log(p)
  end
  puts "#{project}: OK!\n\n"
end

test_project 'testapp'
test_project 'testapp-tomcat'
test_project 'testapp-kotlin' do
  rest = wget("#{BASE_URL}/rest")
  raise "Got #{rest}" unless rest == 'Hello!'

  puts 'testapp-kotlin: REST ok'
end
test_project 'testapp-kotlin-tomcat' do
  rest = wget("#{BASE_URL}/rest")
  raise "Got #{rest}" unless rest == 'Hello!'

  puts 'testapp-kotlin-tomcat: REST ok'
end

puts "All OK!"
