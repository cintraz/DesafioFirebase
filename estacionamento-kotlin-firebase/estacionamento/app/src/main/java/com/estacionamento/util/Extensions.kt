package com.estacionamento.util

import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Fragment.showToast(msg: String) =
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

fun View.showSnackbar(msg: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val snack = Snackbar.make(this, msg, Snackbar.LENGTH_LONG)
    if (action != null && onAction != null) snack.setAction(action) { onAction() }
    snack.show()
}

fun Double.toBRL(): String =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(this)

fun com.google.firebase.Timestamp.toFormattedString(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
    return sdf.format(toDate())
}

fun String.formatarPlaca(): String = uppercase().trim()
