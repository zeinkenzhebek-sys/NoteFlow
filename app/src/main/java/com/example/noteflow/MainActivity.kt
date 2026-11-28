package com.example.noteflow

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast
import org.json.JSONArray

/** Простое приложение для заметок: добавить, посмотреть, удалить (долгое нажатие). */
class MainActivity : Activity() {
    private val notes = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()
        title = "NoteFlow: ${notes.firstOrNull() ?: "нет заметок"}"

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }
        val input = EditText(this).apply { hint = "Новая заметка" }
        val add = Button(this).apply { text = "Добавить" }
        val list = ListView(this)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, notes)
        list.adapter = adapter

        add.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener
            notes.add(0, text); input.text.clear(); save(); adapter.notifyDataSetChanged()
        }
        list.setOnItemLongClickListener { _, _, pos, _ ->
            notes.removeAt(pos); save(); adapter.notifyDataSetChanged()
            Toast.makeText(this, "Заметка удалена", Toast.LENGTH_SHORT).show(); true
        }

        root.addView(input, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        root.addView(add, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        root.addView(list, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun save() {
        getSharedPreferences("notes", Context.MODE_PRIVATE).edit()
            .putString("data", JSONArray(notes).toString()).apply()
    }

    private fun load() {
        val s = getSharedPreferences("notes", Context.MODE_PRIVATE).getString("data", "[]") ?: "[]"
        val arr = JSONArray(s)
        for (i in 0 until arr.length()) notes.add(arr.getString(i))
    }
}
