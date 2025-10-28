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

data class Bahan(val nama: String, var kategori: String)

class BahanFragment : Fragment() {

    private val dataBahan = mutableListOf<Bahan>()
    private lateinit var adapter: BahanAdapter
    private lateinit var lvBahan: ListView
    private lateinit var btnTambahBahan: Button
    private lateinit var gestureDetector: GestureDetector

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_bahan, container, false)

        // Inisialisasi data awal
        dataBahan.addAll(listOf(
            Bahan("Beras", "Bahan Pokok"),
            Bahan("Minyak Goreng", "Minyak"),
            Bahan("Garam", "Bumbu"),
            Bahan("Gula", "Bumbu"),
            Bahan("Telur", "Protein")
        ))

        lvBahan = view.findViewById(R.id.lvBahan)
        btnTambahBahan = view.findViewById(R.id.btnTambahBahan)

        adapter = BahanAdapter(requireContext(), dataBahan)
        lvBahan.adapter = adapter

        btnTambahBahan.setOnClickListener {
            showTambahBahanDialog()
        }

        // Setup gesture detector untuk double tap
        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val position = lvBahan.pointToPosition(e.x.toInt(), e.y.toInt())
                if (position != ListView.INVALID_POSITION) {
                    val selectedBahan = dataBahan[position]
                    showActionDialog(position, selectedBahan)
                }
                return true
            }
        })

        lvBahan.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }

        // Single click untuk menampilkan info
        lvBahan.setOnItemClickListener { _, _, position, _ ->
            val bahan = dataBahan[position]
            Toast.makeText(requireContext(), "${bahan.nama} - ${bahan.kategori}", Toast.LENGTH_SHORT).show()
        }

        return view
    }

    private fun showTambahBahanDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Tambah Bahan Baru")

        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val tvNama = TextView(requireContext())
        tvNama.text = "Nama Bahan:"
        tvNama.textSize = 14f

        val etNama = EditText(requireContext())
        etNama.hint = "Contoh: Bawang Merah"

        val tvKategori = TextView(requireContext())
        tvKategori.text = "Kategori:"
        tvKategori.textSize = 14f
        tvKategori.setPadding(0, 20, 0, 0)

        val spinnerKategori = Spinner(requireContext())
        val kategoriList = listOf(
            "Bahan Pokok",
            "Sayuran",
            "Buah",
            "Protein",
            "Bumbu",
            "Minyak",
            "Susu & Olahan",
            "Lainnya"
        )
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, kategoriList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKategori.adapter = spinnerAdapter

        layout.addView(tvNama)
        layout.addView(etNama)
        layout.addView(tvKategori)
        layout.addView(spinnerKategori)

        builder.setView(layout)

        builder.setPositiveButton("Tambah") { dialog, _ ->
            val namaBahan = etNama.text.toString().trim()
            val kategori = spinnerKategori.selectedItem.toString()

            if (namaBahan.isNotEmpty()) {
                dataBahan.add(Bahan(namaBahan, kategori))
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Bahan $namaBahan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Nama bahan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun showActionDialog(position: Int, bahan: Bahan) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("${bahan.nama}")
        builder.setMessage("Pilih tindakan yang ingin dilakukan:")

        builder.setPositiveButton("Ganti Kategori") { _, _ ->
            showGantiKategoriDialog(position, bahan)
        }

        builder.setNegativeButton("Hapus") { _, _ ->
            dataBahan.removeAt(position)
            adapter.notifyDataSetChanged()
            Toast.makeText(requireContext(), "Bahan ${bahan.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
        }

        builder.setNeutralButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun showGantiKategoriDialog(position: Int, bahan: Bahan) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Ganti Kategori")

        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val tvNama = TextView(requireContext())
        tvNama.text = "Bahan: ${bahan.nama}"
        tvNama.textSize = 16f

        val tvKategoriLama = TextView(requireContext())
        tvKategoriLama.text = "Kategori Lama: ${bahan.kategori}"
        tvKategoriLama.textSize = 14f
        tvKategoriLama.setPadding(0, 10, 0, 10)

        val tvKategoriBaru = TextView(requireContext())
        tvKategoriBaru.text = "Kategori Baru:"
        tvKategoriBaru.textSize = 14f
        tvKategoriBaru.setPadding(0, 10, 0, 0)

        val spinnerKategori = Spinner(requireContext())
        val kategoriList = listOf(
            "Bahan Pokok",
            "Sayuran",
            "Buah",
            "Protein",
            "Bumbu",
            "Minyak",
            "Susu & Olahan",
            "Lainnya"
        )
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, kategoriList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKategori.adapter = spinnerAdapter

        // Set spinner ke kategori saat ini
        val currentIndex = kategoriList.indexOf(bahan.kategori)
        if (currentIndex >= 0) {
            spinnerKategori.setSelection(currentIndex)
        }

        layout.addView(tvNama)
        layout.addView(tvKategoriLama)
        layout.addView(tvKategoriBaru)
        layout.addView(spinnerKategori)

        builder.setView(layout)

        builder.setPositiveButton("Simpan") { dialog, _ ->
            val kategoriBaru = spinnerKategori.selectedItem.toString()
            dataBahan[position].kategori = kategoriBaru
            adapter.notifyDataSetChanged()
            Toast.makeText(requireContext(), "Kategori ${bahan.nama} diubah menjadi $kategoriBaru", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    // Custom Adapter untuk menampilkan Bahan
    class BahanAdapter(
        context: android.content.Context,
        private val bahanList: MutableList<Bahan>
    ) : ArrayAdapter<Bahan>(context, 0, bahanList) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context).inflate(
                android.R.layout.simple_list_item_2,
                parent,
                false
            )

            val bahan = bahanList[position]

            val text1 = view.findViewById<TextView>(android.R.id.text1)
            val text2 = view.findViewById<TextView>(android.R.id.text2)

            text1.text = bahan.nama
            text2.text = "Kategori: ${bahan.kategori}"

            return view
        }
    }
}