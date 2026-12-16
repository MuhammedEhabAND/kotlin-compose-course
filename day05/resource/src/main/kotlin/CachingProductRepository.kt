package org.example

class CachingProductRepository(
    private val inner: ProductRepository,
) : ProductRepository by inner {

    private var cached: List<Product>? = null

    override fun getAll(): Resource<List<Product>> {
        val saved = cached
        if (saved != null) return Resource.Success(saved)
        val result = inner.getAll()        // 2. ask the real one
        if (result is Resource.Success) cached = result.data // 3. remember it, only if it worked
        return result
    }
}