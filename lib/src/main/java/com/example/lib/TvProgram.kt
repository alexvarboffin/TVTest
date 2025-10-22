package com.example.lib

data class TvProgram(
    val title: String,
    val startTime: Long, // Unix timestamp в миллисекундах
    val endTime: Long, // Unix timestamp в миллисекундах
    val description: String? = null,
    val channelName: String? = null
)