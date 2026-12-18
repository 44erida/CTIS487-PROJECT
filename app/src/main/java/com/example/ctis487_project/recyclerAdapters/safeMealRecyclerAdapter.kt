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
import com.example.ctis487_project.databinding.ItemSafeMealBinding

class safeMealRecyclerAdapter (var con:Context,
                           var arr:ArrayList<Meal>):RecyclerView.Adapter<RecyclerView.ViewHolder>()
{
    //to create SAFE MEAL object
    inner class safeMeal(val bindItem: ItemSafeMealBinding)
        :RecyclerView.ViewHolder(bindItem.root)
    {}

    override fun onCreateViewHolder(parent: ViewGroup,//refers to container recyclerview itself
                                    viewType: Int)//that set dif. screen to dif. rows
            : RecyclerView.ViewHolder {

            val bindMeals = ItemSafeMealBinding.inflate(
                LayoutInflater.from(con),parent,false)
            return safeMeal(bindMeals)

    }
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder,
                                  position: Int) {//selected item index
            var selected = arr[position]//selected object

            var mealHolder = holder as safeMeal//type casting convert holder object to EvenItemVH
            mealHolder.bindItem.tvMealSafeTag.text = selected.dietTags
            mealHolder.bindItem.tvMealName.text = selected.name
            mealHolder.bindItem.tvMealSwapTip.text = selected.swapTip
            mealHolder.bindItem.ivMealThumb.setImageResource(R.drawable.food)

    }
    override fun getItemCount(): Int {//recyclerview size-same as arr size
        return arr.size
    }
}