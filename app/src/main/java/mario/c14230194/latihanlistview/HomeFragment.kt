package mario.c14230194.listview

import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import mario.c14230194.latihanlistview.R

class HomeFragment : Fragment() {

    private val data = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var lvHome: ListView
    private lateinit var btnTambah: Button
    private lateinit var gestureDetector: GestureDetector

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        data.addAll(listOf("1", "2", "3", "4", "5"))

        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, data)

        lvHome = view.findViewById(R.id.lvHome)
        lvHome.adapter = adapter

        btnTambah = view.findViewById(R.id.btnTambah)
        btnTambah.setOnClickListener {
            val dtAkhir = Integer.parseInt(data[data.size - 1]) + 1
            data.add("$dtAkhir")
            adapter.notifyDataSetChanged()
        }

        lvHome.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(), data[position], Toast.LENGTH_SHORT).show()
        }

        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val position = lvHome.pointToPosition(e.x.toInt(), e.y.toInt())
                if (position != ListView.INVALID_POSITION) {
                    val selectedItem = data[position]
                    showActionDialog(position, selectedItem)
                }
                return true
            }
        })

        lvHome.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }

        return view
    }

    private fun showActionDialog(position: Int, selectedItem: String) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("ITEM $selectedItem")
        builder.setMessage("Pilih tindakan yang ingin dilakukan:")

        builder.setPositiveButton("Update") { _, _ ->
            showUpdateDialog(position, selectedItem)
        }

        builder.setNegativeButton("Hapus") { _, _ ->
            data.removeAt(position)
            adapter.notifyDataSetChanged()
            Toast.makeText(requireContext(), "Hapus Item $selectedItem", Toast.LENGTH_SHORT).show()
        }

        builder.setNeutralButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun showUpdateDialog(position: Int, oldValue: String) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Update Data")

        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val tvOld = TextView(requireContext())
        tvOld.text = "Data lama: $oldValue"
        tvOld.textSize = 16f

        val etNew = EditText(requireContext())
        etNew.hint = "Masukkan data baru"
        etNew.setText(oldValue)

        layout.addView(tvOld)
        layout.addView(etNew)

        builder.setView(layout)

        builder.setPositiveButton("Simpan") { dialog, _ ->
            val newValue = etNew.text.toString().trim()
            if (newValue.isNotEmpty()) {
                data[position] = newValue
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Data diupdate jadi: $newValue", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Data baru tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }
}