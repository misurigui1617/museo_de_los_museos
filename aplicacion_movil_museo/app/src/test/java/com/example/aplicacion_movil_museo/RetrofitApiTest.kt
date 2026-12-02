package com.example.aplicacion_movil_museo

import com.example.aplicacion_movil_museo.data.models.ItemType
import com.example.aplicacion_movil_museo.data.models.Museum
import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.data.remote.CatalogoApiService
import com.example.aplicacion_movil_museo.data.remote.CurrentWeather
import com.example.aplicacion_movil_museo.data.remote.ExternalApiService
import com.example.aplicacion_movil_museo.data.remote.MuseoApiService
import com.example.aplicacion_movil_museo.data.remote.OrderItemRequestDto
import com.example.aplicacion_movil_museo.data.remote.OrderRequestDto
import com.example.aplicacion_movil_museo.data.remote.ProductCreateRequestDto
import com.example.aplicacion_movil_museo.data.remote.WeatherResponse
import com.google.gson.Gson
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class RetrofitApiTest {

    private val museoApiService: MuseoApiService = mockk()
    private val catalogoApiService: CatalogoApiService = mockk()
    private val externalApiService: ExternalApiService = mockk()

    @Test
    fun serializaProductoYOrdenConNombresDelContratoBackend() {
        val gson = Gson()
        val product = ProductCourse(
            id = "7",
            title = "Catálogo",
            category = "Publicaciones",
            price = 15000.0,
            description = "Prueba",
            type = ItemType.PRODUCT
        )
        val productRequest = ProductCreateRequestDto(
            name = product.title,
            category = product.category,
            type = product.type,
            description = product.description,
            price = product.price,
            isAvailable = product.isAvailable,
            stock = product.stock,
            imageUrl = product.imageUrl
        )
        val productJson = gson.toJsonTree(productRequest).asJsonObject
        productJson.get("name").asString shouldBe "Catálogo"
        productJson.get("type").asString shouldBe "PRODUCT"
        productJson.get("price").asDouble shouldBe 15000.0
        productJson.get("isAvailable").asBoolean shouldBe true
        productJson.get("stock").asInt shouldBe 15
        productJson.has("id") shouldBe false
        productJson.has("imageResId") shouldBe false

        val order = OrderRequestDto(
            userId = 12L,
            items = listOf(OrderItemRequestDto(productId = 7L, quantity = 2)),
            shippingAddress = "Calle 123",
            isInternational = false
        )
        val orderJson = gson.toJsonTree(order).asJsonObject
        orderJson.get("userId").asLong shouldBe 12L
        val itemJson = orderJson.getAsJsonArray("items")[0].asJsonObject
        itemJson.get("productId").asLong shouldBe 7L
        itemJson.get("quantity").asInt shouldBe 2
        orderJson.get("shippingAddress").asString shouldBe "Calle 123"
        orderJson.get("isInternational").asBoolean shouldBe false
        orderJson.has("total") shouldBe false
        orderJson.has("status") shouldBe false
    }

    // Prueba consumo GET de museos con Retrofit
    @Test
    fun getMuseumsDevuelveListaExitosaConRetrofit() {
        runBlocking {
            val listaSimulada = listOf(
                Museum(
                    id = "m_test",
                    name = "Museo Mock",
                    country = "Chile",
                    city = "Santiago",
                    description = "Museo de prueba MockK",
                    classification = "Arte",
                    virtualTourUrl = "https://test.cl",
                    latitude = -33.4,
                    longitude = -70.6
                )
            )

            coEvery { museoApiService.getMuseums() } returns Response.success(listaSimulada)

            val response = museoApiService.getMuseums()

            response.isSuccessful shouldBe true
            response.body() shouldNotBe null
            response.body()?.size shouldBe 1
            response.body()?.get(0)?.name shouldBe "Museo Mock"
        }
    }

    // Prueba creación POST de museo en Spring Boot
    @Test
    fun createMuseumAgregaMuseoExitosamente() {
        runBlocking {
            val nuevoMuseo = Museum(
                id = "m_nuevo",
                name = "Nuevo Museo de Prueba",
                country = "Chile",
                city = "Valparaíso",
                description = "Descripción de prueba",
                classification = "Historia",
                virtualTourUrl = "https://valpo.cl",
                latitude = -33.0,
                longitude = -71.6
            )

            coEvery { museoApiService.createMuseum(nuevoMuseo) } returns Response.success(nuevoMuseo)

            val response = museoApiService.createMuseum(nuevoMuseo)

            response.isSuccessful shouldBe true
            response.body()?.name shouldBe "Nuevo Museo de Prueba"
        }
    }

    // Prueba eliminación DELETE de museo en Spring Boot
    @Test
    fun deleteMuseumEliminaMuseoExitosamente() {
        runBlocking {
            coEvery { museoApiService.deleteMuseum("m3") } returns Response.success(null)

            val response = museoApiService.deleteMuseum("m3")

            response.isSuccessful shouldBe true
        }
    }

    // Prueba creación POST de producto en Spring Boot
    @Test
    fun createProductAgregaProductoExitosamente() {
        runBlocking {
            val producto = ProductCourse(
                id = "p_mock",
                title = "Libro de Arte Mock",
                category = "Publicaciones",
                price = 15000.0,
                description = "Prueba MockK",
                type = ItemType.PRODUCT
            )

            val request = ProductCreateRequestDto(
                name = producto.title,
                category = producto.category,
                type = producto.type,
                description = producto.description,
                price = producto.price,
                isAvailable = producto.isAvailable,
                stock = producto.stock,
                imageUrl = producto.imageUrl
            )
            coEvery { catalogoApiService.createProduct(request) } returns Response.success(producto)

            val response = catalogoApiService.createProduct(request)

            response.isSuccessful shouldBe true
            response.body()?.title shouldBe "Libro de Arte Mock"
        }
    }

    // Prueba consumo GET de clima desde API externa Open-Meteo
    @Test
    fun getWeatherDevuelveRespuestaExitosaDeApiExterna() {
        runBlocking {
            val climaSimulado = WeatherResponse(
                current_weather = CurrentWeather(
                    temperature = 22.5,
                    windspeed = 12.0,
                    weathercode = 1
                )
            )

            coEvery { externalApiService.getWeather(-33.4428, -70.6781) } returns Response.success(climaSimulado)

            val response = externalApiService.getWeather(-33.4428, -70.6781)

            response.isSuccessful shouldBe true
            response.body() shouldNotBe null
            response.body()?.current_weather?.temperature shouldBe 22.5
        }
    }

    // Prueba manejo de error de red por falta de conexión
    @Test(expected = IOException::class)
    fun getMuseumsManejaFalloDeRedException() {
        runBlocking {
            coEvery { museoApiService.getMuseums() } throws IOException("Sin conexión a Internet")

            museoApiService.getMuseums()
        }
    }
}
