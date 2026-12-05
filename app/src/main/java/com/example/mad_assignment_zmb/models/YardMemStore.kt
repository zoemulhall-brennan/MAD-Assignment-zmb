package com.example.mad_assignment_zmb.models

import com.google.gson.GsonBuilder
import java.util.concurrent.atomic.AtomicLong
import java.io.File
import com.google.gson.reflect.TypeToken

class YardMemStore(private val file: File) {
    private val yards = ArrayList<YardModel>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    fun findAll(): List<YardModel> {
        return yards
    }

    fun create(yard: YardModel) {
        yard.id = lastId.incrementAndGet()
        yards.add(yard)
        save()
    }

    fun update(yard: YardModel): Boolean {
        val foundYard = findOne(yard.id)
        return if (foundYard != null) {
            foundYard.title = yard.title
            foundYard.desc = yard.desc
            foundYard.price = yard.price
            foundYard.websitelink = yard.websitelink
            foundYard.phone_num = yard.phone_num
            foundYard.age_limit = yard.age_limit
            foundYard.select_image = yard.select_image // Update the image URI
            foundYard.x = yard.x
            foundYard.y = yard.y
            save()
            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val found = findOne(id)
        return if (found != null) {
            yards.remove(found)
            save()
            true
        } else {
            false
        }
    }

    fun findOne(id: Long): YardModel? {
        return yards.find { p -> p.id == id }
    }

    private fun load() {
        if (!file.exists()) return
        val type = object : TypeToken<ArrayList<YardModel>>() {}.type
        val loaded: ArrayList<YardModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()
        yards.clear()
        yards.addAll(loaded)
        lastId.set(yards.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(yards))
    }
}
