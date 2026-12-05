package com.example.mad_assignment_zmb

import com.example.mad_assignment_zmb.models.YardMemStore
import java.io.File
import android.content.Context
object AppData {
    lateinit var yards: YardMemStore

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "yard_list.json")
        yards = YardMemStore(file)
    }
}