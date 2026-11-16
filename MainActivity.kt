package com.woba.gestion

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var db: DatabaseHelper
    private lateinit var root: LinearLayout
    private val money = { v: Long -> String.format(Locale.FRANCE, "%,d FCFA", v).replace(',', ' ') }
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) createPdf(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DatabaseHelper(this)
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 36)
            setBackgroundColor(0xFFF3F6FA.toInt())
        }
        scroll.addView(root); setContentView(scroll); render()
    }

    private fun label(text: String, size: Float = 16f, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text; textSize = size; setTextColor(0xFF172033.toInt())
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 9, 0, 9)
        }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; setOnClickListener { action() }
    }

    private fun render() {
        root.removeAllViews()
        root.addView(label("WOBA GESTION", 27f, true))
        root.addView(label("Suivi des entrées et sorties • FCFA", 14f))
        root.addView(label("SYNTHÈSE FINANCIÈRE", 18f, true))
        val now = Calendar.getInstance()
        val d = dayBounds(now); val w = weekBounds(now); val m = monthBounds(now)
        addSummary("Aujourd'hui", d.first, d.second)
        addSummary("Cette semaine", w.first, w.second)
        addSummary("Ce mois", m.first, m.second)
        root.addView(label("OPÉRATIONS", 18f, true))
        root.addView(button("+ Enregistrer une entrée") { showTransactionDialog("ENTRÉE") })
        root.addView(button("− Enregistrer une dépense") { showTransactionDialog("SORTIE") })
        root.addView(button("Exporter le rapport PDF") {
            pdfLauncher.launch("Rapport_WOBA_${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.pdf")
        })
        root.addView(label("HISTORIQUE DES OPÉRATIONS", 18f, true))
        val items = db.all()
        if (items.isEmpty()) root.addView(label("Aucune opération enregistrée."))
        items.take(100).forEach { item ->
            val sign = if (item.type == "ENTRÉE") "+" else "−"
            val tv = label("$sign ${money(item.amount)} • ${item.category}\n${item.note}\n${dateFormat.format(Date(item.createdAt))}", 14f)
            tv.setBackgroundColor(0xFFFFFFFF.toInt()); tv.setPadding(14, 12, 14, 12)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 5, 0, 5); root.addView(tv, lp)
        }
    }

    private fun addSummary(title: String, start: Long, end: Long) {
        val (income, expense) = db.totals(start, end)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(16, 10, 16, 10)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        card.addView(label(title, 17f, true))
        card.addView(label("Entrées : ${money(income)}", 15f))
        card.addView(label("Sorties : ${money(expense)}", 15f))
        card.addView(label("Solde net : ${money(income - expense)}", 16f, true))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, 5, 0, 8); root.addView(card, lp)
    }

    private fun showTransactionDialog(type: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 6, 22, 0) }
        val amount = EditText(this).apply { hint = "Montant en FCFA"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val category = EditText(this).apply { hint = "Catégorie (vente, transport, achat...)" }
        val note = EditText(this).apply { hint = "Motif / description" }
        box.addView(amount); box.addView(category); box.addView(note)
        AlertDialog.Builder(this).setTitle(if (type == "ENTRÉE") "Nouvelle entrée" else "Nouvelle dépense")
            .setView(box).setNegativeButton("Annuler", null)
            .setPositiveButton("Enregistrer") { _, _ ->
                val value = amount.text.toString().toLongOrNull()
                val cat = category.text.toString().trim()
                if (value == null || value <= 0 || cat.isBlank()) {
                    Toast.makeText(this, "Montant valide et catégorie obligatoires.", Toast.LENGTH_LONG).show()
                } else {
                    db.add(type, value, cat, note.text.toString().trim())
                    Toast.makeText(this, "Opération enregistrée.", Toast.LENGTH_SHORT).show()
                    render()
                }
            }.show()
    }

    private fun dayBounds(source: Calendar): Pair<Long, Long> {
        val c = source.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis; c.add(Calendar.DAY_OF_MONTH, 1)
        return start to c.timeInMillis
    }
    private fun weekBounds(source: Calendar): Pair<Long, Long> {
        val c = source.clone() as Calendar
        c.firstDayOfWeek = Calendar.MONDAY
        c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis; c.add(Calendar.DAY_OF_YEAR, 7)
        return start to c.timeInMillis
    }
    private fun monthBounds(source: Calendar): Pair<Long, Long> {
        val c = source.clone() as Calendar
        c.set(Calendar.DAY_OF_MONTH, 1)
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis; c.add(Calendar.MONTH, 1)
        return start to c.timeInMillis
    }

    private fun createPdf(uri: Uri) {
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val paint = Paint().apply { textSize = 18f; isFakeBoldText = true }
        var y = 55f
        canvas.drawText("WOBA GESTION - RAPPORT FINANCIER", 40f, y, paint)
        paint.textSize = 11f; paint.isFakeBoldText = false; y += 30
        canvas.drawText("Généré le : ${dateFormat.format(Date())}", 40f, y, paint); y += 35
        val cal = Calendar.getInstance()
        listOf("JOUR" to dayBounds(cal), "SEMAINE" to weekBounds(cal), "MOIS" to monthBounds(cal)).forEach { (name, range) ->
            val (inc, out) = db.totals(range.first, range.second)
            paint.isFakeBoldText = true; canvas.drawText(name, 40f, y, paint); y += 18
            paint.isFakeBoldText = false
            canvas.drawText("Entrées : ${money(inc)}", 50f, y, paint); y += 16
            canvas.drawText("Sorties : ${money(out)}", 50f, y, paint); y += 16
            canvas.drawText("Solde net : ${money(inc - out)}", 50f, y, paint); y += 28
        }
        paint.isFakeBoldText = true; canvas.drawText("Dernières opérations", 40f, y, paint); y += 22
        paint.isFakeBoldText = false
        db.all().take(25).forEach { item ->
            if (y < 810) {
                canvas.drawText("${dateFormat.format(Date(item.createdAt))} | ${item.type} | ${money(item.amount)} | ${item.category}".take(95), 40f, y, paint)
                y += 16
            }
        }
        pdf.finishPage(page)
        try {
            contentResolver.openOutputStream(uri)?.use { pdf.writeTo(it) }
            Toast.makeText(this, "Rapport PDF enregistré.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur lors de la création du PDF.", Toast.LENGTH_LONG).show()
        } finally { pdf.close() }
    }
}
