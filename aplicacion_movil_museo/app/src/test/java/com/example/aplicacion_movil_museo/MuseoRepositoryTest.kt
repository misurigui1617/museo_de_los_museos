package com.example.aplicacion_movil_museo

import com.example.aplicacion_movil_museo.data.models.ItemType
import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MuseoRepositoryTest {

    @Before
    fun setUp() {
        MuseoRepository.clearCart()
        MuseoRepository.logout()
        MuseoRepository.updateUserProfile("Carlos Cliente", "cliente@museo.cl", "demo", "")
    }

    // Prueba inicio de sesión con credenciales correctas
    @Test
    fun loginConCredencialesValidasRetornaTrue() {
        val resultado = MuseoRepository.login("cliente@museo.cl", "demo")
        assertTrue(resultado)
        assertEquals("Carlos Cliente", MuseoRepository.currentUser.value.name)
    }

    // Prueba rechazo de inicio de sesión con credenciales incorrectas
    @Test
    fun loginConCredencialesInvalidasRetornaFalse() {
        val resultado = MuseoRepository.login("correo_falso@museo.cl", "clave_erronea")
        assertFalse(resultado)
    }

    // Prueba registro de usuario nuevo en el sistema
    @Test
    fun registrarNuevoUsuarioLoAgregaCorrectamente() {
        val exito = MuseoRepository.registerUser("Nuevo Estudiante", "nuevo@museo.cl", "password123", "")
        assertTrue(exito)
        val loginExitoso = MuseoRepository.login("nuevo@museo.cl", "password123")
        assertTrue(loginExitoso)
    }

    // Prueba agregar y quitar museos de favoritos
    @Test
    fun toggleFavoritoAgragayEliminaMuseo() {
        val museoId = "m_mmdh"
        val estadoInicial = MuseoRepository.isFavorite(museoId)

        MuseoRepository.toggleFavorite(museoId)
        val estadoModificado = MuseoRepository.isFavorite(museoId)

        assertNotEquals(estadoInicial, estadoModificado)
    }

    // Prueba agregar productos al carrito de compras
    @Test
    fun agregarProductoAlCarritoActualizaLista() {
        val producto = ProductCourse(
            id = "test_p1",
            title = "Curso Test",
            category = "Cursos",
            price = 20000.0,
            description = "Descripción Test",
            type = ItemType.COURSE
        )

        MuseoRepository.addToCart(producto, 2)
        val cart = MuseoRepository.cart.value

        assertEquals(1, cart.size)
        assertEquals("test_p1", cart[0].productCourse.id)
        assertEquals(2, cart[0].quantity)
    }

    // Prueba cálculo de tarifas de envío nacional e internacional
    @Test
    fun calcularEnvioNacionalEInternacional() {
        val costoNacional = MuseoRepository.calculateShipping(isInternational = false, itemsCount = 2)
        val costoInternacional = MuseoRepository.calculateShipping(isInternational = true, itemsCount = 2)

        assertEquals(7000.0, costoNacional, 0.1)
        assertEquals(31000.0, costoInternacional, 0.1)
    }

    // Prueba confirmación de compra y vaciado del carrito
    @Test
    fun submitOrderVaciaElCarritoYGeneraOrden() {
        val producto = ProductCourse(
            id = "test_p2",
            title = "Publicación Test",
            category = "Publicaciones",
            price = 15000.0,
            description = "Libro de prueba",
            type = ItemType.PRODUCT
        )
        MuseoRepository.addToCart(producto, 1)

        val orden = MuseoRepository.submitOrder("Av. Siempreviva 742", isInternational = false)

        assertNotNull(orden)
        assertTrue(MuseoRepository.cart.value.isEmpty())
        assertEquals("Av. Siempreviva 742", orden?.shippingAddress)
    }

    // Prueba validación de QR correcto y rechazo de QR desconocido
    @Test
    fun processQrCodeValidosYRechazoDeCodigosDesconocidos() {
        val qrValido = MuseoRepository.processQrCode("MMDH-CHILE")
        assertNotNull(qrValido)
        assertEquals("Museo de la Memoria y los Derechos Humanos", qrValido?.title)

        val qrInvalido = MuseoRepository.processQrCode("CODIGO_FALSO_INEXISTENTE")
        assertNull(qrInvalido)
    }
}
