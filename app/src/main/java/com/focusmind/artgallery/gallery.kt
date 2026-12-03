package com.focusmind.artgallery

data class Painting(
    var id_lukisan: Int,
    var id_user: Int,
    var username: String,
    var judul: String,
    var kategori: String,
    var jenis_gambar: String,   // "Template" atau "External Image"
    var gambar: String,         // nama drawable atau URL
    var deskripsi: String,
    var created_at: String,
    var jumlah_like: Int,
    var sudah_like: Int         // 1 = user ini sudah like
)

object GalleryData {
    // emulator -> 10.0.2.2 ; HP asli -> IP laptop
    val BASE_URL = "http://10.0.2.2/Project_Native/"

    var idUser: Int = 0
    var username: String = ""
    var fotoProfil: String = ""
}