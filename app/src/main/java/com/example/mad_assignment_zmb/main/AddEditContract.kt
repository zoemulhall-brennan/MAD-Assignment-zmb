package com.example.mad_assignment_zmb

import com.example.mad_assignment_zmb.models.YardModel
interface AddEditContract {

    interface View {
        fun showYard(yard: YardModel)
        fun showTitleRequiredError()
        fun showInvalidPriceError()
        fun showYardCreated()
        fun showYardUpdated()
        fun showYardNotFound()
        fun close()
    }

    interface Presenter {
        fun start()
        fun saveYard(
            title: String,
            description: String,
            price: String,
            websiteLink: String,
            phoneNum: String,
            ageLimit: String,
            xText: String,
            yText: String,
            image: String
        )
    }
}