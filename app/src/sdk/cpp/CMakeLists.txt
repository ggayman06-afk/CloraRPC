cmake_minimum_required(VERSION 3.22.1)
project(clora_presence CXX)

find_package(discord_partner_sdk REQUIRED CONFIG)

add_library(clora_presence SHARED presence_jni.cpp)
target_link_libraries(clora_presence discord_partner_sdk::discord_partner_sdk)
