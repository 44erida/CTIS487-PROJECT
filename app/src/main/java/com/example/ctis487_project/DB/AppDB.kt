import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.data.Allergy
import com.example.ctis487_project.data.AllergyDao
import com.example.ctis487_project.data.MealDao
import com.example.ctis487_project.data.User
import com.example.ctis487_project.data.UserDao

@Database(entities = [User::class, Meal::class, Allergy::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun mealDao(): MealDao
    abstract fun allergyDao(): AllergyDao
}