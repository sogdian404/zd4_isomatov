package com.bignerdranch.android.zd4_isomatov

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


var crimeList = mutableListOf<Crime>()
class CrimeListFragment() : Fragment() {

    lateinit var backButton : Button
    lateinit var removeSolved : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime_list, container, false)

        backButton = view.findViewById(R.id.back_button)
        removeSolved = view.findViewById(R.id.removeSolved)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler)

        val db = MainDB.getDb(this.requireContext())

        removeSolved.setOnClickListener {
            Thread{
                db.getDao().deleteCompletedItems()
            }.start()
        }

        db.getDao().getAllItems().asLiveData().observe(this.requireContext() as LifecycleOwner){

            crimeList.clear()
            it.forEach {
                crimeList.add(Crime(id = it.id, title = it.title, suspect = it.suspect, date = it.date, solved = it.solved))
            }

            recyclerView.layoutManager = LinearLayoutManager(this.requireContext())
            recyclerView.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

                override fun onCreateViewHolder(
                    parent: ViewGroup,
                    viewType: Int,
                ): RecyclerView.ViewHolder {
                    val view = LayoutInflater.from(parent.context).inflate(R.layout.item_crime, parent, false)
                    return object : RecyclerView.ViewHolder(view) {}
                }

                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

                    val titleText = holder.itemView.findViewById<TextView>(R.id.item_title)
                    val suspectText = holder.itemView.findViewById<TextView>(R.id.item_suspect)
                    val dateText = holder.itemView.findViewById<TextView>(R.id.item_date)
                    val solved = holder.itemView.findViewById<CheckBox>(R.id.item_solved)

                    titleText.setText(crimeList[position].title)
                    suspectText.setText(crimeList[position].suspect)
                    dateText.setText(crimeList[position].date)
                    solved.apply {
                        isEnabled = false
                        isChecked = crimeList[position].solved
                    }

                    holder.itemView.setOnClickListener {
                        val crimeFragment = CrimeFragment(crimeList[position])
                        parentFragmentManager
                            .beginTransaction()
                            .replace(R.id.fragment_container, crimeFragment)
                            .commit()
                    }
                }

                override fun getItemCount() = crimeList.size

            }

        }


        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        return view
    }
}