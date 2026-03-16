package org.katoridao.asm_kot1041_ph64276.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Product (
    val id: String,
    val name: String,
    val image: String,
    val price: Int,
    val size: String,
    val origin: String,
    val status: String,
    val category: String
): Parcelable