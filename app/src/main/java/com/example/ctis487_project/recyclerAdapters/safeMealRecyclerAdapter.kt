package com.example.ctis487_project.recyclerAdapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.DB.User
import com.example.ctis487_project.R
import com.example.ctis487_project.RecipePage
import com.example.ctis487_project.databinding.ItemRiskyMealBinding
import com.example.ctis487_project.databinding.ItemSafeMealBinding

class safeMealRecyclerAdapter(var con: Context, var arr: ArrayList<Meal>, var currentUser: User?)
    : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        const val TYPE_SAFE = 0
        const val TYPE_RISKY = 1
    }
    inner class safeMeal(val bindItem: ItemSafeMealBinding) : RecyclerView.ViewHolder(bindItem.root)
    inner class riskyMeal(val bindItem: ItemRiskyMealBinding) : RecyclerView.ViewHolder(bindItem.root)

    fun updateList(newList: List<Meal>) {
        arr.clear()
        val prefs = con.getSharedPreferences("allergy_guard_prefs", Context.MODE_PRIVATE)
        val hidden = prefs.getStringSet("hidden_" + currentUser?.id, emptySet()).orEmpty()
        arr.addAll(newList.filterNot { it.imageRes in hidden })
        notifyDataSetChanged()
    }

    private fun isMealSafe(meal: Meal, user: User?): Boolean {
        if (user == null) return true

        val userAllergenWords = user.allergies.toWordSet()
        val mealAllergenWords = meal.allergens.toWordSet()
        val hasAllergenConflict =
            userAllergenWords.isNotEmpty() && userAllergenWords.intersect(mealAllergenWords).isNotEmpty()
        if (hasAllergenConflict) return false

        val userRestrictions = currentUser?.restrictions.orEmpty()
        val mealTags = meal.dietTags

        val userWords = userRestrictions.toWordSet()
        val mealWords = mealTags.toWordSet()

        val hasSharedWord = userWords.isNotEmpty() && userWords.intersect(mealWords).isNotEmpty()
        if (hasSharedWord == false && userWords.isNotEmpty()) return false

        return true
    }

    override fun getItemViewType(position: Int): Int {
        return if (isMealSafe(arr[position], currentUser)) TYPE_SAFE else TYPE_RISKY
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
        val imageId = con.resources.getIdentifier(selected.imageRes, "drawable", con.packageName)
        val photo = if (imageId != 0) imageId else R.drawable.food
        when (holder) {
            is safeMeal -> {
                holder.bindItem.tvMealName.text = selected.name
                holder.bindItem.tvMealSafeTag.text = selected.dietTags
                holder.bindItem.tvMealSwapTip.text = selected.swapTip
                holder.bindItem.ivMealThumb.setImageResource(photo)

                val context = holder.bindItem.openMeal.context
                holder.bindItem.openMeal.setOnClickListener {
                    val intent = Intent(context, RecipePage::class.java).apply {
                        putExtra("meal_recipe", selected.recipe)
                        putExtra("name",selected.name)
                        putExtra("photo", photo)
                    }
                    context.startActivity(intent)
                }
            }
            is riskyMeal -> {
                holder.bindItem.ivRiskyThumb.setImageResource(photo)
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
    private fun String.toWordSet(): Set<String> =
        lowercase()
            .split(Regex("[^a-z0-9]+"))
            .map { it.trim() }
            .filter { it.length > 1 } // drops stray single letters like "s" or "-"
            .toSet()
}