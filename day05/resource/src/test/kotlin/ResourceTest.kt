package org.example

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ResourceTest {

    private val latte = Product("p1", "Latte", "لاتيه", 4_500, "hot")
    private val mocha = Product("p2", "Iced Mocha", "موكا مثلجة", 5_000, "cold")
    private val menu = listOf(latte, mocha)

    private val networkFailure = Resource.Failure(AppError.Network)

    // ---------- Resource ----------

    @Test
    fun `map transforms success data`() {
        assertEquals(Resource.Success(10), Resource.Success(5).map { it * 2 })
    }

    @Test
    fun `map leaves failure and loading unchanged`() {
        val failure: Resource<Int> = networkFailure
        val loading: Resource<Int> = Resource.Loading

        assertEquals(networkFailure, failure.map { it * 2 })
        assertEquals(Resource.Loading, loading.map { it * 2 })
    }

    @Test
    fun `fold calls the function that matches the state`() {
        fun describe(resource: Resource<Int>): String = resource.fold(
            onLoading = { "loading" },
            onSuccess = { "got $it" },
            onFailure = { "error $it" },
        )

        assertEquals("loading", describe(Resource.Loading))
        assertEquals("got 5", describe(Resource.Success(5)))
        assertEquals("error Network", describe(networkFailure))
    }

    @Test
    fun `getOrNull returns data only for success`() {
        val failure: Resource<Int> = networkFailure
        val loading: Resource<Int> = Resource.Loading

        assertEquals(5, Resource.Success(5).getOrNull())
        assertNull(failure.getOrNull())
        assertNull(loading.getOrNull())
    }

    @Test
    fun `toResource keeps the value of a successful result`() {
        assertEquals(Resource.Success(42), runCatching { "42".toInt() }.toResource())
    }

    @Test
    fun `toResource maps IOException to Network`() {
        val result = runCatching<Int> { throw IOException("no internet") }

        assertEquals(networkFailure, result.toResource())
    }

    @Test
    fun `toResource maps any other exception to Unknown with its message`() {
        val result = runCatching<Int> { throw IllegalStateException("boom") }

        assertEquals(Resource.Failure(AppError.Unknown("boom")), result.toResource())
    }

    @Test
    fun `a resource of product can be used as a resource of any`() {
        val resource: Resource<Any> = Resource.Success(latte) // compiles because of "out"

        assertEquals(latte, resource.getOrNull())
    }

    // ---------- FakeProductRepository ----------

    @Test
    fun `getById returns the product when the id exists`() {
        assertEquals(Resource.Success(latte), FakeProductRepository(menu).getById("p1"))
    }

    @Test
    fun `getById returns NotFound for an unknown id`() {
        assertEquals(Resource.Failure(AppError.NotFound("zz")), FakeProductRepository(menu).getById("zz"))
    }

    @Test
    fun `a broken repository fails every call`() {
        val broken = FakeProductRepository(menu, failWith = AppError.Network)

        assertEquals(networkFailure, broken.getAll())
        assertEquals(networkFailure, broken.getById("p1"))
        assertEquals(networkFailure, broken.getByCategory("hot"))
    }

    @Test
    fun `getByCategory returns only matching products`() {
        assertEquals(Resource.Success(listOf(latte)), FakeProductRepository(menu).getByCategory("hot"))
    }

    // ---------- CachingProductRepository ----------

    @Test
    fun `cache asks the inner repository only once`() {
        val fake = FakeProductRepository(menu)
        val cache = CachingProductRepository(fake)

        assertEquals(Resource.Success(menu), cache.getAll())
        assertEquals(Resource.Success(menu), cache.getAll())
        assertEquals(1, fake.getAllCalls)
    }

    @Test
    fun `cache does not remember a failure`() {
        val fake = FakeProductRepository(menu, failWith = AppError.Network)
        val cache = CachingProductRepository(fake)

        assertEquals(networkFailure, cache.getAll())
        assertEquals(networkFailure, cache.getAll())
        assertEquals(2, fake.getAllCalls)
    }

    @Test
    fun `getByCategory bypasses the cache`() {
        val fake = FakeProductRepository(menu)
        val cache = CachingProductRepository(fake)

        cache.getAll()
        cache.getByCategory("hot")

        // "by inner" forwards getByCategory to the fake, and the fake calls its OWN getAll(),
        // not the cached override. Delegation is not inheritance.
        assertEquals(2, fake.getAllCalls)
    }
}
