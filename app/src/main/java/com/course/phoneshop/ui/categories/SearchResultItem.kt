package com.course.phoneshop.ui.categories

sealed class SearchResultItem {
    abstract val id: Int
    abstract val name: String
    abstract val price: Double
    abstract val type: String

    data class ProductItem(
        val product: com.course.phoneshop.data.models.Product
    ) : SearchResultItem() {
        override val id: Int get() = product.id
        override val name: String get() = product.name
        override val price: Double get() = product.price
        override val type: String = "Товар"
    }

    data class ServiceItem(
        val service: com.course.phoneshop.data.models.Service
    ) : SearchResultItem() {
        override val id: Int get() = service.id
        override val name: String get() = service.name
        override val price: Double get() = service.price
        override val type: String = "Услуга"
    }
}