package com.example.mad_assignment_zmb

import com.example.mad_assignment_zmb.models.YardMemStore
import com.example.mad_assignment_zmb.models.YardModel

class AddEditPresenter  (
    private val view: AddEditContract.View,
    private val store: YardMemStore,
    private val editingId: Long?
) : AddEditContract.Presenter {

    override fun start() {
        val id = editingId ?: return
        val yard = store.findOne(id)
        if (yard == null) {
            view.showYardNotFound()
        } else {
            view.showYard(yard)
        }
    }

    override fun saveYard(
        title: String,
        description: String,
        price: String,
        websiteLink: String,
        phoneNum: String,
        ageLimit: String,
        xText: String,
        yText: String,
        imageUri: String
    ) {
        if (title.isEmpty()) {
            view.showTitleRequiredError()
            return
        }

        val price = price.toDoubleOrNull()
        if (price == null) {
            view.showInvalidPriceError()
            return
        }

        val x = xText.toDoubleOrNull()
        val y = yText.toDoubleOrNull()

        if (editingId == null) {
            store.create(
                YardModel(
                    title = title,
                    desc = description,
                    price = price,
                    websitelink = websiteLink,
                    phone_num = phoneNum,
                    age_limit = ageLimit,
                    x = x ?: 0.0,
                    y = y ?: 0.0,
                    select_image = imageUri
                )
            )
            view.showYardCreated()
        } else {
            store.update(
                YardModel(
                    id = editingId,
                    title = title,
                    desc = description,
                    price = price,
                    websitelink = websiteLink,
                    phone_num = phoneNum,
                    age_limit = ageLimit,
                    x = x ?: 0.0,
                    y = y ?: 0.0,
                    select_image = imageUri
                )
            )
            view.showYardUpdated()
        }
        view.close()
    }
}