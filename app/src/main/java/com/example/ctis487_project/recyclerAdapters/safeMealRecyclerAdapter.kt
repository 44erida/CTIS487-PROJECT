package com.example.ctis487_project.recyclerAdapters

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.R
import com.example.ctis487_project.databinding.ItemRiskyMealBinding
import com.example.ctis487_project.databinding.ItemSafeMealBinding

class safeMealRecyclerAdapter(var con: Context, var arr: ArrayList<Meal>)
    : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        const val TYPE_SAFE = 0
        const val TYPE_RISKY = 1
    }
    inner class safeMeal(val bindItem: ItemSafeMealBinding) : RecyclerView.ViewHolder(bindItem.root)
    inner class riskyMeal(val bindItem: ItemRiskyMealBinding) : RecyclerView.ViewHolder(bindItem.root)

    fun updateList(newList: List<Meal>) {
        arr.clear()
        arr.addAll(newList)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (arr[position].dietTags.contains("safe", ignoreCase = true)) TYPE_SAFE else TYPE_RISKY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(con)
        return if (viewType == TYPE_SAFE)
            safeMeal(ItemSafeMealBinding.inflate(inflater, parent, false))
        else
            riskyMeal(ItemRiskyMealBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val selected = arr[position]
        when (holder) {
            is safeMeal -> {
                holder.bindItem.tvMealName.text = selected.name
                holder.bindItem.tvMealSafeTag.text = selected.dietTags
                holder.bindItem.tvMealSwapTip.text = selected.swapTip
                holder.bindItem.ivMealThumb.setImageResource(R.drawable.food)
            }
            is riskyMeal -> {
                holder.bindItem.tvRiskyMealName.text = selected.name
                holder.bindItem.tvRiskyTag.text = selected.dietTags
                holder.bindItem.tvRiskyWarning.text = selected.swapTip
            }
        }
    }

    override fun getItemCount() = arr.size
    fun getItemAt(position: Int): Meal = arr[position]
    fun removeAt(position: Int) {
        arr.removeAt(position)
        notifyItemRemoved(position)
    }
}