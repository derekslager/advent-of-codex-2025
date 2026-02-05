# frozen_string_literal: true

Dir[File.join(__dir__, "test_*.rb")].sort.each do |path|
  require path unless path.end_with?("test_all.rb")
end
