package com.course.phoneshop.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.course.phoneshop.R
import com.course.phoneshop.data.models.Category
import com.course.phoneshop.data.models.Product
import com.course.phoneshop.data.models.Service

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "phoneshop.db"
        private const val DATABASE_VERSION = 2


        const val TABLE_CATEGORIES = "categories"
        const val COLUMN_CATEGORY_ID = "category_id"
        const val COLUMN_CATEGORY_NAME = "category_name"
        const val COLUMN_CATEGORY_ICON = "category_icon"


        const val TABLE_PRODUCTS = "products"
        const val COLUMN_PRODUCT_ID = "product_id"
        const val COLUMN_PRODUCT_NAME = "product_name"
        const val COLUMN_PRODUCT_PRICE = "price"
        const val COLUMN_PRODUCT_DESCRIPTION = "description"
        const val COLUMN_PRODUCT_IMAGE = "image_res_id"


        const val TABLE_SERVICES = "services"
        const val COLUMN_SERVICE_ID = "service_id"
        const val COLUMN_SERVICE_NAME = "service_name"
        const val COLUMN_SERVICE_PRICE = "price"
        const val COLUMN_SERVICE_DESCRIPTION = "description"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createCategoriesTable = """
            CREATE TABLE $TABLE_CATEGORIES (
                $COLUMN_CATEGORY_ID INTEGER PRIMARY KEY,
                $COLUMN_CATEGORY_NAME TEXT NOT NULL,
                $COLUMN_CATEGORY_ICON INTEGER NOT NULL
            )
        """.trimIndent()


        val createProductsTable = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COLUMN_PRODUCT_ID INTEGER PRIMARY KEY,
                $COLUMN_PRODUCT_NAME TEXT NOT NULL,
                $COLUMN_PRODUCT_PRICE REAL NOT NULL,
                $COLUMN_PRODUCT_DESCRIPTION TEXT NOT NULL,
                $COLUMN_PRODUCT_IMAGE INTEGER NOT NULL,
                $COLUMN_CATEGORY_ID INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_CATEGORY_ID) REFERENCES $TABLE_CATEGORIES($COLUMN_CATEGORY_ID)
            )
        """.trimIndent()


        val createServicesTable = """
            CREATE TABLE $TABLE_SERVICES (
                $COLUMN_SERVICE_ID INTEGER PRIMARY KEY,
                $COLUMN_SERVICE_NAME TEXT NOT NULL,
                $COLUMN_SERVICE_PRICE REAL NOT NULL,
                $COLUMN_SERVICE_DESCRIPTION TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createCategoriesTable)
        db.execSQL(createProductsTable)
        db.execSQL(createServicesTable)


        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {

            db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_SERVICES")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
            onCreate(db)
        }
    }

    private fun insertInitialData(db: SQLiteDatabase) {

        val categories = listOf(
            "INSERT INTO $TABLE_CATEGORIES VALUES (1, 'Смартфоны', ${R.drawable.ic_smartphone})",
            "INSERT INTO $TABLE_CATEGORIES VALUES (2, 'Планшеты', ${R.drawable.ic_tablet})",
            "INSERT INTO $TABLE_CATEGORIES VALUES (3, 'Услуги', ${R.drawable.ic_services})",
            "INSERT INTO $TABLE_CATEGORIES VALUES (4, 'Аксессуары', ${R.drawable.ic_accessories})"
        )
        categories.forEach { db.execSQL(it) }


        val smartphones = listOf(
            "INSERT INTO $TABLE_PRODUCTS VALUES (1, 'iPhone 15 Pro', 99990.0, 'Флагманский смартфон от Apple с титановым корпусом', ${R.drawable.iphone_15_pro}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (2, 'Samsung Galaxy S24', 89990.0, 'Мощный Android смартфон с AI функциями', ${R.drawable.samsung_s24}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (3, 'Xiaomi 14', 59990.0, 'Флагман от Xiaomi с камерой Leica', ${R.drawable.xiaomi_14}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (4, 'Google Pixel 8', 69990.0, 'Смартфон с лучшей камерой и чистым Android', ${R.drawable.pixel_8}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (5, 'OnePlus 12', 64990.0, 'Мощный смартфон с быстрой зарядкой', ${R.drawable.oneplus_12}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (6, 'Samsung Galaxy A54', 29990.0, 'Бюджетный смартфон с хорошей камерой', ${R.drawable.samsung_a54}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (7, 'iPhone 14', 69990.0, 'Предыдущее поколение iPhone по отличной цене', ${R.drawable.iphone_14}, 1)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (8, 'Xiaomi Redmi Note 13', 19990.0, 'Популярный бюджетный смартфон', ${R.drawable.redmi_note_13}, 1)"
        )
        smartphones.forEach { db.execSQL(it) }


        val tablets = listOf(
            "INSERT INTO $TABLE_PRODUCTS VALUES (50, 'iPad Air 5', 59990.0, 'Мощный планшет для работы и творчества', ${R.drawable.ipad_air}, 2)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (51, 'Samsung Tab S9', 79990.0, 'Флагманский Android планшет', ${R.drawable.samsung_tab}, 2)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (52, 'Xiaomi Pad 6', 34990.0, 'Бюджетный планшет с хорошим экраном', ${R.drawable.xiaomi_pad}, 2)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (53, 'iPad 10', 39990.0, 'Базовый iPad для повседневных задач', ${R.drawable.ipad_10}, 2)"
        )
        tablets.forEach { db.execSQL(it) }


        val accessories = listOf(
            "INSERT INTO $TABLE_PRODUCTS VALUES (100, 'Чехол для iPhone 15 Pro', 1990.0, 'Прозрачный силиконовый чехол с защитой от ударов', ${R.drawable.iphone_case}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (101, 'Защитное стекло Samsung', 890.0, '3D защитное стекло для экрана с олеофобным покрытием', ${R.drawable.screen_protector}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (102, 'Беспроводная зарядка', 2490.0, 'Быстрая беспроводная зарядка 15W с охлаждением', ${R.drawable.wireless_charger}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (103, 'Наушники TWS', 3990.0, 'Беспроводные наушники с шумоподавлением', ${R.drawable.tws_headphones}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (104, 'Power Bank 10000 mAh', 1890.0, 'Компактный power bank с быстрой зарядкой', ${R.drawable.power_bank}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (105, 'Кабель USB-C', 490.0, 'Прочный кабель длиной 1.5 метра с защитой от перегибов', ${R.drawable.usb_cable}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (106, 'Держатель для телефона в авто', 1290.0, 'Магнитный держатель на вентиляционную решетку', ${R.drawable.car_holder}, 4)",
            "INSERT INTO $TABLE_PRODUCTS VALUES (107, 'Внешний аккумулятор', 2990.0, 'Power Bank 20000 mAh с поддержкой PD', ${R.drawable.external_battery}, 4)"
        )
        accessories.forEach { db.execSQL(it) }

        // Вставляем услуги
        val services = listOf(
            "INSERT INTO $TABLE_SERVICES VALUES (200, 'Замена экрана', 2990.0, 'Профессиональная замена разбитого экрана')",
            "INSERT INTO $TABLE_SERVICES VALUES (201, 'Замена аккумулятора', 1990.0, 'Установка нового оригинального аккумулятора')",
            "INSERT INTO $TABLE_SERVICES VALUES (202, 'Чистка от пыли и влаги', 990.0, 'Полная чистка устройства')",
            "INSERT INTO $TABLE_SERVICES VALUES (203, 'Восстановление ПО', 1490.0, 'Перепрошивка и восстановление системы')",
            "INSERT INTO $TABLE_SERVICES VALUES (204, 'Замена динамика', 1290.0, 'Ремонт и замена speaker')",
            "INSERT INTO $TABLE_SERVICES VALUES (205, 'Замена корпуса', 2490.0, 'Восстановление внешнего вида устройства')",
            "INSERT INTO $TABLE_SERVICES VALUES (206, 'Диагностика', 0.0, 'Бесплатная диагностика неисправностей')"
        )
        services.forEach { db.execSQL(it) }
    }

    // Методы для работы с категориями
    fun getAllCategories(): List<Category> {
        val categories = mutableListOf<Category>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CATEGORIES,
            null, null, null, null, null, null
        )

        cursor.use {
            while (it.moveToNext()) {
                val category = Category(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORY_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_CATEGORY_NAME)),
                    imageResId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORY_ICON))
                )
                categories.add(category)
            }
        }
        return categories
    }


    fun getProductsByCategory(categoryId: Int): List<Product> {
        val products = mutableListOf<Product>()
        val db = readableDatabase
        val selection = "$COLUMN_CATEGORY_ID = ?"
        val selectionArgs = arrayOf(categoryId.toString())

        val cursor = db.query(
            TABLE_PRODUCTS,
            null, selection, selectionArgs, null, null, COLUMN_PRODUCT_NAME
        )

        cursor.use {
            while (it.moveToNext()) {
                val product = Product(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)),
                    imageResId = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE)),
                    categoryId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORY_ID))
                )
                products.add(product)
            }
        }
        return products
    }

    fun getProductById(productId: Int): Product? {
        val db = readableDatabase
        val selection = "$COLUMN_PRODUCT_ID = ?"
        val selectionArgs = arrayOf(productId.toString())

        val cursor = db.query(
            TABLE_PRODUCTS,
            null, selection, selectionArgs, null, null, null
        )

        cursor.use {
            if (it.moveToFirst()) {
                return Product(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)),
                    imageResId = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE)),
                    categoryId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORY_ID))
                )
            }
        }
        return null
    }


    fun getAllServices(): List<Service> {
        val services = mutableListOf<Service>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SERVICES,
            null, null, null, null, null, COLUMN_SERVICE_NAME
        )

        cursor.use {
            while (it.moveToNext()) {
                val service = Service(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_SERVICE_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_SERVICE_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_DESCRIPTION))
                )
                services.add(service)
            }
        }
        return services
    }

    fun getServiceById(serviceId: Int): Service? {
        val db = readableDatabase
        val selection = "$COLUMN_SERVICE_ID = ?"
        val selectionArgs = arrayOf(serviceId.toString())

        val cursor = db.query(
            TABLE_SERVICES,
            null, selection, selectionArgs, null, null, null
        )

        cursor.use {
            if (it.moveToFirst()) {
                return Service(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_SERVICE_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_SERVICE_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_DESCRIPTION))
                )
            }
        }
        return null
    }


    fun searchProductsAndServices(query: String): List<Any> {
        val results = mutableListOf<Any>()
        val searchQuery = "%$query%"
        val db = readableDatabase

        // Ищем товары
        val productsCursor = db.rawQuery("""
            SELECT * FROM $TABLE_PRODUCTS 
            WHERE $COLUMN_PRODUCT_NAME LIKE ? OR $COLUMN_PRODUCT_DESCRIPTION LIKE ?
        """, arrayOf(searchQuery, searchQuery))

        productsCursor.use {
            while (it.moveToNext()) {
                val product = Product(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)),
                    imageResId = it.getInt(it.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE)),
                    categoryId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORY_ID))
                )
                results.add(product)
            }
        }


        val servicesCursor = db.rawQuery("""
            SELECT * FROM $TABLE_SERVICES 
            WHERE $COLUMN_SERVICE_NAME LIKE ? OR $COLUMN_SERVICE_DESCRIPTION LIKE ?
        """, arrayOf(searchQuery, searchQuery))

        servicesCursor.use {
            while (it.moveToNext()) {
                val service = Service(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_SERVICE_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_NAME)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_SERVICE_PRICE)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_SERVICE_DESCRIPTION))
                )
                results.add(service)
            }
        }

        return results
    }
}