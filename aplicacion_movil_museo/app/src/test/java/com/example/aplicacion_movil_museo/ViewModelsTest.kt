package com.example.aplicacion_movil_museo

import com.example.aplicacion_movil_museo.data.models.ItemType
import com.example.aplicacion_movil_museo.data.models.ProductCourse
import com.example.aplicacion_movil_museo.viewmodel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Prueba estado de login y registro en AuthViewModel
    @Test
    fun authViewModelManejaLoginYRegistro() {
        val viewModel = AuthViewModel()
        val loginCorrecto = viewModel.login("cliente@museo.cl", "demo")
        assertTrue(loginCorrecto)
        assertEquals("Carlos Cliente", viewModel.currentUser.value.name)
    }

    // Prueba adición de productos al carrito desde CatalogoViewModel
    @Test
    fun catalogoViewModelAgregaProductosAlCarrito() {
        val viewModel = CatalogoViewModel()
        val producto = ProductCourse(
            id = "test_vm_p1",
            title = "Manual de Museología",
            category = "Libros",
            price = 12000.0,
            description = "Manual de prueba",
            type = ItemType.PRODUCT
        )

        viewModel.addToCart(producto, 1)
        val cartViewModel = CarritoViewModel()

        assertTrue(cartViewModel.cart.value.any { it.productCourse.id == "test_vm_p1" })
    }

    // Prueba actualización de perfil de usuario en PerfilViewModel
    @Test
    fun perfilViewModelActualizaPerfilDeUsuario() {
        val viewModel = PerfilViewModel()
        viewModel.updateUserProfile("Carlos Modificado", "carlos_nuevo@museo.cl", "demo123", "")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Carlos Modificado", viewModel.currentUser.value.name)
        assertEquals("carlos_nuevo@museo.cl", viewModel.currentUser.value.email)
    }

    // Prueba procesamiento de lecturas QR en QrViewModel
    @Test
    fun qrViewModelProcesaCodigoQrValido() {
        val viewModel = QrViewModel()
        val resultado = viewModel.processQrCode("MUSEO-M3")

        assertNotNull(resultado)
        assertEquals("Museo Nacional de Bellas Artes", resultado?.title)
    }
}
