package com.example.mad_assignment_zmb

import com.example.mad_assignment_zmb.models.YardModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
class AddEditPresenter  (
    private val view: AddEditContract.View,
    private val editingId: Long?
) : AddEditContract.Presenter {

    private val yards = FirebaseFirestore.getInstance().collection("yards")

    override fun start() {
        val id = editingId ?: return
        yards.document(id.toString()).get()
            .addOnSuccessListener { doc ->
                val yard = doc.toObject(YardModel::class.java)
                if (yard != null) view.showYard(yard) else view.showYardNotFound()
            }
            .addOnFailureListener {
                view.showYardNotFound()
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
            // CREATE: find the current highest id, then save with the next number
            yards.orderBy("id", Query.Direction.DESCENDING).limit(1).get()
                .addOnSuccessListener { snapshot ->
                    val maxId = snapshot.documents.firstOrNull()?.getLong("id") ?: 0L
                    val newId = maxId + 1

                    val yard = YardModel(
                        id = newId,
                        title = title,
                        desc = description,
                        price = price,
                        websitelink = websiteLink,
                        phone_num = phoneNum,
                        age_limit = ageLimit,
                        select_image = imageUri,
                        x =  x ?: 0.0,
                        y =  y ?: 0.0
                    )

                    yards.document(newId.toString()).set(yard)
                        .addOnSuccessListener {
                            view.showYardCreated()
                            view.close()
                        }
                }
        } else {
            // EDIT: reuse the existing id
            val yard = YardModel(
                id = editingId,
                title = title,
                desc = description,
                price = price,
                websitelink = websiteLink,
                phone_num = phoneNum,
                age_limit = ageLimit,
                select_image = imageUri,
                x =  x ?: 0.0,
                y =  y ?: 0.0
            )

            yards.document(editingId.toString()).set(yard)
                .addOnSuccessListener {
                    view.showYardUpdated()
                    view.close()
                }
        }
        }
    }