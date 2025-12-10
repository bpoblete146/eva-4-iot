package com.example.myapplications

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddNoticiaActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var noticiaId: String? = null

    private lateinit var etTitulo: EditText
    private lateinit var etResumen: EditText
    private lateinit var etContenido: EditText
    private lateinit var etAutor: EditText
    private lateinit var etImageUrl: EditText // Nuevo campo para la URL
    private lateinit var ivImagenNoticia: ImageView
    private lateinit var btnGuardar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_noticia)

        db = FirebaseFirestore.getInstance()
        noticiaId = intent.getStringExtra("noticia_id")

        etTitulo = findViewById(R.id.etTitulo)
        etResumen = findViewById(R.id.etResumen)
        etContenido = findViewById(R.id.etContenido)
        etAutor = findViewById(R.id.etAutor)
        etImageUrl = findViewById(R.id.etImageUrl)
        ivImagenNoticia = findViewById(R.id.ivImagenNoticia)
        btnGuardar = findViewById(R.id.btnGuardar)

        // Opcional: Cargar vista previa de la imagen cuando el usuario pega la URL
        etImageUrl.addTextChangedListener {
            val url = it.toString()
            if (url.isNotEmpty()) {
                Glide.with(this).load(url).into(ivImagenNoticia)
            }
        }

        if (noticiaId != null) {
            title = "Editar Noticia"
            btnGuardar.text = "Actualizar"
            db.collection("noticias").document(noticiaId!!).get().addOnSuccessListener { document ->
                if (document != null) {
                    val noticia = document.toObject(Noticia::class.java)
                    etTitulo.setText(noticia?.titulo)
                    etResumen.setText(noticia?.resumen)
                    etContenido.setText(noticia?.contenido)
                    etAutor.setText(noticia?.autor)
                    etImageUrl.setText(noticia?.imageUrl)
                }
            }
        } else {
            title = "Agregar Noticia"
            btnGuardar.text = "Guardar"
        }

        btnGuardar.setOnClickListener {
            saveNoticia()
        }
    }

    private fun saveNoticia() {
        val titulo = etTitulo.text.toString()
        val resumen = etResumen.text.toString()
        val contenido = etContenido.text.toString()
        val autor = etAutor.text.toString()
        val imageUrl = etImageUrl.text.toString() // Obtenemos la URL del campo de texto

        if (titulo.isNotEmpty() && resumen.isNotEmpty() && contenido.isNotEmpty() && autor.isNotEmpty()) {
            if (noticiaId != null) {
                // Actualizar noticia existente
                val noticiaActualizada = mapOf(
                    "titulo" to titulo,
                    "resumen" to resumen,
                    "contenido" to contenido,
                    "autor" to autor,
                    "imageUrl" to imageUrl // Guardamos la nueva URL
                )
                db.collection("noticias").document(noticiaId!!).update(noticiaActualizada)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Noticia actualizada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error al actualizar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // Crear nueva noticia
                val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val noticia = Noticia(null, titulo, resumen, contenido, autor, fecha, imageUrl)
                db.collection("noticias").add(noticia)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Noticia guardada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
        }
    }
}