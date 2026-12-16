package org.example

class FakeProductRepository(
    private val products: List<Product>,
    private val failWith: AppError? = null,
) : ProductRepository {

    var getAllCalls = 0
        private set          // everyone can read it, only this class can change it

    override fun getAll(): Resource<List<Product>> {
        getAllCalls++
        if(failWith != null) {return Resource.Failure(failWith)}
        return Resource.Success(products)
    }

    override fun getById(id: String): Resource<Product> {
        val product = products.find { it.id == id }
        return when {
            failWith != null -> Resource.Failure(failWith)
            product != null -> Resource.Success(product)
            else ->Resource.Failure(AppError.Unknown(message = "Product Not Found!"))
        }
    }

    override fun getByCategory(categoryId: String): Resource<List<Product>> =
        getAll().map { list -> list.filter { it.categoryId == categoryId } }
}