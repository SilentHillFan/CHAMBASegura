package com.example.chambasegura

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.chambasegura.ui.auth.LoginTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba de interfaz del login con la herramienta de pruebas de Compose.
 *
 * Se usa `createAndroidComposeRule<MainActivity>` (y no `createComposeRule`)
 * por dos razones:
 *  1. La actividad esta anotada con @AndroidEntryPoint; sin ese componente
 *     Hilt no puede inyectar el ViewModel y la prueba falla.
 *  2. La actividad ya monta el grafo de navegacion, cuyo destino inicial es
 *     el login: no hace falta volver a llamar `setContent`, con lo que se
 *     prueba la pantalla real tal cual la ve el usuario.
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Test
    fun `el_boton_de_acceso_esta_deshabilitado_sin_campos_y_habilitado_al_capturarlos`() {
        regla.onNodeWithTag(LoginTestTags.BOTON_ACCESO).assertIsDisplayed()
        regla.onNodeWithTag(LoginTestTags.BOTON_ACCESO).assertIsNotEnabled()

        regla.onNodeWithTag(LoginTestTags.CORREO).performTextInput("ayalahumberto200@gmail.com")
        regla.onNodeWithTag(LoginTestTags.CONTRASENA).performTextInput("secreta123")

        regla.onNodeWithTag(LoginTestTags.BOTON_ACCESO).assertIsEnabled()
    }

    @Test
    fun `un_correo_invalido_muestra_un_mensaje_de_error`() {
        regla.onNodeWithTag(LoginTestTags.CORREO).performTextInput("no-es-correo")
        regla.onNodeWithTag(LoginTestTags.CONTRASENA).performTextInput("secreta123")
        regla.onNodeWithTag(LoginTestTags.BOTON_ACCESO).performClick()

        regla.onNodeWithText("Captura un correo valido").assertIsDisplayed()
    }

    @Test
    fun `los_elementos_principales_del_wireframe_estan_en_pantalla`() {
        regla.onNodeWithText("CHAMBASegura").assertIsDisplayed()
        regla.onNodeWithText("Trabajando local, con vision global").assertIsDisplayed()
        regla.onNodeWithText("Iniciar sesion").assertIsDisplayed()
        regla.onNodeWithText("Crear cuenta nueva").assertIsDisplayed()
        regla.onNodeWithText("¿Olvidaste tu contrasena?").assertIsDisplayed()
    }

    @Test
    fun `el_toggle_de_contrasena_alterna_su_descripcion_de_accesibilidad`() {
        regla.onNodeWithContentDescription("Mostrar contrasena").assertIsDisplayed()
        regla.onNodeWithContentDescription("Mostrar contrasena").performClick()
        regla.onNodeWithContentDescription("Ocultar contrasena").assertIsDisplayed()
    }
}
