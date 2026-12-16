package org.example
// T is only returned (out), ID is only a parameter (in)
interface Repository< out T, in ID> {
    fun getAll(): Resource<List<T>>
    fun getById(id: ID): Resource<T>
}

interface ProductRepository : Repository<Product, String> {
    fun getByCategory(categoryId: String): Resource<List<Product>>
}
