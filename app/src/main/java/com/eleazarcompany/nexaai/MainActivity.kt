package com.eleazarcompany.nexaai

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexaApp() }
    }
}

internal data class Knowledge(val area: String, val title: String, val body: String, val keywords: List<String>)

private val topics = listOf(
    "Conocimiento general" to "Historia, geografía, cultura, matemáticas y ciencia.",
    "Mundo DJ" to "BPM, beatmatching, tonalidad, ecualización, efectos, transiciones, controladores y producción.",
    "Sexualidad y salud sexual" to "Anatomía, consentimiento, relaciones, placer, anticoncepción, ITS y bienestar sexual con respeto y sin juicios.",
    "Ciencia y tecnología" to "Física, química, biología, astronomía, informática, programación y electrónica.",
    "Educación e idiomas" to "Gramática, lectura, escritura, idiomas y aprendizaje paso a paso.",
    "Salud y bienestar" to "Información educativa, nutrición y primeros auxilios con orientación responsable.",
    "Medicina y salud" to "Anatomía, especialidades médicas, prevención, enfermedades, primeros auxilios y uso seguro de medicamentos.",
    "Medicina avanzada" to "Cardiología, neurología, neumología, endocrinología, pediatría, obstetricia, farmacología y salud pública.",
    "Vida cotidiana" to "Cocina, hogar, agricultura, reparaciones y herramientas.",
    "Creatividad" to "Ideas, escritura, diseño y creación musical original.",
    "Asistente personal" to "Organización, cálculos, notas y productividad."
)

private val starterKnowledge = listOf(
    Knowledge("Mundo DJ", "Qué son los BPM", "BPM significa beats por minuto: indica cuántos pulsos tiene una pieza musical en un minuto. Para mezclar dos temas, iguala gradualmente sus BPM y escucha que los golpes principales coincidan.", listOf("bpm", "beats", "tempo", "velocidad")),
    Knowledge("Mundo DJ", "Beatmatching básico", "El beatmatching consiste en sincronizar el tempo y los golpes de dos canciones. Ajusta el pitch para acercar los BPM y usa el jog wheel para corregir pequeños desfases; practica con frases musicales de 8 o 16 compases.", listOf("beatmatching", "sincronizar", "mezclar", "jog")),
    Knowledge("Mundo DJ", "Ecualización al mezclar", "La ecualización separa graves, medios y agudos. En una transición evita mantener dos líneas de bajo fuertes al mismo tiempo: intercambia los graves de forma gradual y escucha siempre la mezcla completa.", listOf("ecualizacion", "eq", "graves", "medios", "agudos")),
    Knowledge("Mundo DJ", "Mezcla armónica", "La mezcla armónica busca combinar canciones cuyas tonalidades sean compatibles. La rueda Camelot es una ayuda práctica, pero no sustituye al oído: prueba la transición y evita forzarla si las melodías chocan.", listOf("tonalidad", "armonica", "camelot", "key")),
    Knowledge("Sexualidad y salud sexual", "Consentimiento", "El consentimiento debe ser libre, informado, específico, entusiasta y reversible. Todas las personas pueden cambiar de opinión en cualquier momento. El silencio, la presión o estar incapacitado no equivalen a consentimiento.", listOf("consentimiento", "permiso", "limites", "presion")),
    Knowledge("Sexualidad y salud sexual", "Anticoncepción y prevención de ITS", "Hay distintos métodos anticonceptivos; el preservativo externo o interno ayuda a reducir el riesgo de muchas infecciones de transmisión sexual y también puede prevenir embarazos. La elección del método depende de cada persona y conviene recibir orientación sanitaria confidencial.", listOf("anticoncepcion", "condon", "preservativo", "its", "infecciones")),
    Knowledge("Sexualidad y salud sexual", "Respuesta sexual humana", "El deseo y la excitación varían mucho entre personas y situaciones. No existe una frecuencia universal correcta para el deseo ni para los orgasmos. La comunicación, la comodidad, el consentimiento y la ausencia de dolor son importantes.", listOf("deseo", "excitacion", "orgasmo", "placer")),
    Knowledge("Ciencia y tecnología", "Cómo funciona una contraseña segura", "Usa contraseñas largas y únicas para cada servicio; un administrador de contraseñas ayuda a crearlas y guardarlas. Activa la autenticación en dos pasos y nunca compartas códigos de acceso.", listOf("contraseña", "seguridad", "cuenta", "privacidad")),
    Knowledge("Mundo DJ", "Estructura musical y frases", "Muchas canciones de música electrónica se organizan en frases de 8, 16 o 32 compases. Cuenta las frases y prepara la entrada o salida de una pista en un punto musical lógico, como el inicio de una nueva frase.", listOf("frases", "compases", "estructura", "intro", "outro")),
    Knowledge("Mundo DJ", "Ganancia y niveles", "Ajusta la ganancia de cada canal para mantener niveles saludables y evitar que el medidor llegue constantemente a rojo. Deja margen antes del limitador y revisa el nivel de salida principal.", listOf("ganancia", "gain", "volumen", "clip", "rojo", "niveles")),
    Knowledge("Mundo DJ", "Uso de filtros", "Un filtro pasa-altos reduce progresivamente las frecuencias graves y un pasa-bajos reduce las agudas. Úsalos con moderación durante transiciones; los movimientos extremos pueden quitar energía o producir mezclas débiles.", listOf("filtro", "pasa altos", "pasa bajos", "filter")),
    Knowledge("Mundo DJ", "Preparar una transición", "Escucha la frase de la pista que está sonando, elige un punto de entrada musical en la siguiente y revisa que sus tonalidades y energía funcionen juntas. Introduce la nueva pista gradualmente y controla los graves con el ecualizador.", listOf("transicion", "entrada", "salida", "mezcla")),
    Knowledge("Mundo DJ", "Reverb y delay", "La reverb crea una sensación de espacio y el delay repite el sonido. En una mezcla, automatiza o reduce el efecto al terminar la frase para evitar que las repeticiones se acumulen y enturbien el siguiente tema.", listOf("reverb", "reverberacion", "delay", "eco", "efectos")),
    Knowledge("Mundo DJ", "Preparar una biblioteca musical", "Organiza la música con etiquetas de género, BPM, tonalidad y energía. Usa archivos de audio obtenidos legalmente y conserva copias de seguridad de tus listas y puntos de referencia.", listOf("biblioteca musical", "organizar musica", "etiquetas", "playlists", "listas")),
    Knowledge("Mundo DJ", "Cuidado auditivo del DJ", "La exposición prolongada a música alta puede dañar la audición. Usa protección auditiva adecuada, toma descansos en lugares tranquilos y evita subir el volumen para compensar un monitoreo deficiente.", listOf("oidos", "audicion", "proteccion auditiva", "volumen alto")),
    Knowledge("Sexualidad y salud sexual", "Anatomía sexual básica", "Los cuerpos presentan variaciones naturales. La vulva incluye estructuras externas como labios y clítoris; la vagina es el canal interno. El pene, los testículos y otras estructuras también varían en tamaño y apariencia. La anatomía por sí sola no determina el placer ni la identidad.", listOf("anatomia", "vulva", "vagina", "clitoris", "pene", "testiculos")),
    Knowledge("Sexualidad y salud sexual", "Comunicación y placer", "Hablar con la pareja sobre preferencias, límites y comodidad ayuda a construir experiencias íntimas respetuosas. No hay una técnica universal: cada persona puede expresar lo que le agrada o no, y cualquiera puede detenerse en cualquier momento.", listOf("comunicacion", "pareja", "intimidad", "preferencias", "placer")),
    Knowledge("Sexualidad y salud sexual", "Lubricación y comodidad", "La lubricación puede variar por excitación, hormonas, medicamentos, estrés y etapa de vida. Un lubricante compatible con el preservativo puede reducir fricción. Si hay dolor persistente, irritación o sangrado, conviene consultar a un profesional de salud.", listOf("lubricacion", "lubricante", "sequedad", "dolor", "friccion")),
    Knowledge("Sexualidad y salud sexual", "Anticoncepción de emergencia", "La anticoncepción de emergencia puede reducir la posibilidad de embarazo después de una relación sin protección o un fallo del método. Las opciones y el tiempo de uso varían; busca orientación farmacéutica o sanitaria cuanto antes. No protege contra infecciones de transmisión sexual.", listOf("emergencia", "pastilla del dia siguiente", "anticoncepcion de emergencia")),
    Knowledge("Sexualidad y salud sexual", "Pruebas de infecciones de transmisión sexual", "Muchas ITS pueden no causar síntomas. Las pruebas adecuadas dependen del tipo de contacto y del tiempo transcurrido. Si hubo una posible exposición, solicita orientación clínica sobre qué pruebas realizar y cuándo repetirlas; evita automedicarte.", listOf("prueba", "pruebas", "its", "vih", "clamidia", "gonorrea")),
    Knowledge("Sexualidad y salud sexual", "Deseo sexual y diferencias individuales", "El deseo sexual puede cambiar con la edad, el estrés, la salud, los medicamentos y la relación. Tener poco deseo o mucho deseo no es automáticamente un problema. Si un cambio preocupa o causa malestar, puede hablarse con un profesional sin vergüenza.", listOf("libido", "deseo sexual", "poco deseo", "mucho deseo")),
    Knowledge("Sexualidad y salud sexual", "Orgasmo: variaciones normales", "No todas las personas experimentan el orgasmo de la misma manera ni en cada encuentro. No alcanzar el orgasmo no significa necesariamente que algo esté mal. La presión por lograrlo puede dificultar el disfrute; la comunicación y la comodidad importan más que cumplir una expectativa.", listOf("orgasmo", "eyaculacion", "climax", "no puedo llegar")),
    Knowledge("Sexualidad y salud sexual", "Preservativos: uso correcto", "Revisa la fecha y el empaque, abre sin objetos cortantes, coloca el preservativo antes del contacto genital y usa uno nuevo en cada práctica. No reutilices preservativos ni uses lubricantes aceitosos con látex; sigue las instrucciones del fabricante.", listOf("preservativo", "condon", "latex", "proteccion")),
    Knowledge("Educación e idiomas", "Aprender con práctica espaciada", "Divide el tema en sesiones breves, intenta recordar la información sin mirar tus notas y repasa después de intervalos crecientes. La práctica de recuperación y el repaso espaciado suelen ayudar más que releer muchas veces seguidas.", listOf("estudiar", "memoria", "aprendizaje", "repasar", "estudio")),
    Knowledge("Vida cotidiana", "Primeros pasos ante una quemadura leve", "Enfría la quemadura con agua corriente fresca durante 20 minutos. No apliques hielo, mantequilla ni remedios caseros. Busca atención urgente si es extensa, profunda, química o eléctrica, afecta cara, manos, genitales o articulaciones, o aparecen signos preocupantes.", listOf("quemadura", "primeros auxilios", "agua fria", "hielo")),
    Knowledge("Salud y bienestar", "Cuándo pedir ayuda urgente", "Ante dificultad para respirar, dolor intenso en el pecho, pérdida del conocimiento, signos de accidente cerebrovascular o hemorragia grave, llama al servicio de emergencias local. Esta biblioteca ofrece información educativa y no sustituye una valoración médica.", listOf("emergencia", "urgencias", "respirar", "dolor pecho", "desmayo")),

    Knowledge("Mundo DJ", "Conteo de compases", "Cuenta los pulsos de cada compás y reconoce frases de 8, 16 y 32 compases. En muchos estilos electrónicos una frase nueva coincide con cambios de percusión, bajo o melodía. Usa audífonos y prepara la entrada en el inicio de una frase.", listOf("contar compases", "frase musical", "estructura", "cuenta")),
    Knowledge("Mundo DJ", "Ajustar pitch y tempo", "El control pitch cambia la velocidad y, según el equipo, también puede cambiar la tonalidad. Ajusta poco a poco, escucha la estabilidad del ritmo y evita correcciones bruscas. La sincronización automática ayuda, pero aprende a corregir de oído.", listOf("pitch", "tempo", "velocidad", "fader")),
    Knowledge("Mundo DJ", "Ganancia de entrada y master", "Ajusta primero la ganancia de cada canal para que los picos no saturen. Después controla el nivel master y el amplificador. No compenses una señal distorsionada bajando solo el volumen de los altavoces: corrige la etapa donde ocurre la saturación.", listOf("trim", "master", "ganancia entrada", "saturacion")),
    Knowledge("Mundo DJ", "Monitoreo con audífonos", "Preescucha la siguiente pista por cue antes de enviarla al público. Ajusta la mezcla cue/master para oír el canal entrante y compara el ritmo con la pista principal. Mantén el volumen de audífonos moderado para proteger la audición.", listOf("cue", "preescucha", "audifonos", "monitor")),
    Knowledge("Mundo DJ", "Conexiones RCA, XLR y TRS", "RCA suele transportar audio no balanceado; XLR y TRS pueden transportar señal balanceada cuando el equipo está diseñado para ello. Usa cables adecuados a las entradas y salidas, baja niveles antes de conectar y evita forzar conectores.", listOf("rca", "xlr", "trs", "cables", "conectar")),
    Knowledge("Mundo DJ", "Controladores y software DJ", "Un controlador envía órdenes al software y normalmente necesita una computadora, aunque algunos modelos funcionan de forma autónoma. Comprueba compatibilidad, drivers, mapeo MIDI, salidas de audio y requisitos del fabricante antes de comprar o configurar.", listOf("controladora", "controlador", "midi", "software dj")),
    Knowledge("Mundo DJ", "Preparar un set DJ", "Define el estilo, energía y duración del set. Ordena pistas por energía, BPM y tonalidad, pero deja espacio para leer al público. Prepara puntos cue y planes alternativos; evita depender de una lista rígida.", listOf("set", "sesion", "playlist", "ordenar canciones")),
    Knowledge("Mundo DJ", "Grabar una sesión", "Graba la salida adecuada del mezclador o software, revisa el nivel para evitar clipping y haz una prueba antes del set completo. Respeta licencias y permisos de la música al compartir la grabación.", listOf("grabar set", "record", "grabacion", "sesion")),
    Knowledge("Mundo DJ", "Música y derechos de autor", "Que una canción esté disponible en internet no significa que sea libre de uso. Para publicar mezclas, streams o producciones revisa licencias, permisos de sincronización y reglas de la plataforma. Conserva comprobantes de las licencias.", listOf("copyright", "derechos autor", "licencia musica", "publicar mezcla")),
    Knowledge("Mundo DJ", "Producción musical: MIDI y audio", "MIDI guarda instrucciones como notas, duración y velocidad; no es una grabación de sonido. El audio contiene la señal sonora. Puedes editar MIDI como interpretación y procesar audio con ecualización, compresión y efectos.", listOf("midi", "audio", "produccion", "secuenciador")),
    Knowledge("Mundo DJ", "Compresión de audio", "Un compresor reduce el rango dinámico cuando la señal supera un umbral. Ajusta threshold, ratio, attack y release según la fuente. Una compresión excesiva puede quitar pegada y aumentar fatiga auditiva.", listOf("compresor", "compression", "threshold", "ratio", "attack", "release")),
    Knowledge("Mundo DJ", "Evitar clipping digital", "El clipping ocurre cuando la señal supera el máximo digital y produce distorsión. Deja margen en canales, buses y master; revisa medidores en cada etapa y no normalices una mezcla saturada esperando recuperar el audio original.", listOf("clipping", "clip", "distorsion", "0 dbfs")),
    Knowledge("Mundo DJ", "Transición por corte y mezcla larga", "Un corte cambia de pista de forma rápida y puede funcionar en estilos enérgicos o cambios de frase. Una mezcla larga superpone pistas gradualmente. Elige según el género, la estructura, la energía y la compatibilidad de las canciones.", listOf("corte", "mezcla larga", "transicion rapida", "blend")),
    Knowledge("Mundo DJ", "Revisar archivos de música", "Comprueba que los archivos no estén dañados, que la frecuencia de muestreo y el formato sean compatibles y que los metadatos estén correctos. Mantén copias de seguridad y evita convertir repetidamente archivos con pérdida.", listOf("mp3", "wav", "flac", "formato audio", "archivos")),
    Knowledge("Sexualidad y salud sexual", "Privacidad y preguntas íntimas", "Puedes hacer preguntas íntimas sin vergüenza. Comparte solo los detalles necesarios y evita incluir nombres, direcciones o datos que te identifiquen. Las respuestas son educativas y no sustituyen una consulta clínica.", listOf("pregunta intima", "vergüenza", "privacidad", "confidencial")),
    Knowledge("Sexualidad y salud sexual", "Consentimiento en relaciones", "El consentimiento se conversa y se comprueba; no se presupone por una relación previa, matrimonio, ropa, coqueteo o actividad anterior. Debe mantenerse durante toda la experiencia y puede retirarse en cualquier momento.", listOf("pareja", "consentimiento", "relacion", "aceptar")),
    Knowledge("Sexualidad y salud sexual", "Orientación sexual e identidad", "La orientación sexual describe hacia quién puede sentir atracción una persona; la identidad de género se refiere a cómo vive su género. Son aspectos distintos y cada persona tiene derecho a definirlos sin presión ni discriminación.", listOf("orientacion", "identidad", "atraccion", "genero")),
    Knowledge("Sexualidad y salud sexual", "Masturbación y bienestar", "La masturbación es una conducta común y, en general, no causa daño por sí misma. No existe una frecuencia universal correcta. Si produce dolor, lesiones, angustia o interfiere con la vida cotidiana, busca orientación sanitaria.", listOf("masturbacion", "autoerotismo", "frecuencia", "mitos")),
    Knowledge("Sexualidad y salud sexual", "Dolor durante las relaciones", "El dolor no debe ignorarse ni soportarse por obligación. Detén la actividad si duele; puede relacionarse con fricción, infección, tensión, condiciones ginecológicas o urológicas, entre otras causas. Si persiste, aparece sangrado o hay fiebre, busca atención médica.", listOf("dolor sexo", "dolor relaciones", "dispareunia", "sangrado")),
    Knowledge("Sexualidad y salud sexual", "Embarazo: cuándo hacer una prueba", "Una prueba de embarazo en orina suele ser más fiable desde el primer día de retraso menstrual; si no sabes cuándo llegará el periodo, sigue las indicaciones del test y considera realizarla al menos 21 días después de la relación de riesgo. Consulta si el resultado no concuerda con los síntomas.", listOf("prueba embarazo", "retraso", "test embarazo", "embarazo")),
    Knowledge("Sexualidad y salud sexual", "ITS: señales de alerta", "Algunas infecciones pueden causar secreción inusual, llagas, ardor al orinar, dolor pélvico o testicular, pero muchas no presentan síntomas. No te diagnostiques por una lista: solicita pruebas y evita relaciones sin barrera hasta recibir orientación clínica.", listOf("ardor", "secrecion", "llagas", "sintomas its")),
    Knowledge("Sexualidad y salud sexual", "PrEP y PEP frente al VIH", "La PrEP es medicación preventiva para personas con posibilidad de exposición al VIH y requiere valoración y seguimiento clínico. La PEP es una intervención urgente después de una posible exposición y debe iniciarse cuanto antes, dentro de las 72 horas. Acude a urgencias o a un servicio de salud.", listOf("prep", "pep", "vih", "exposicion")),
    Knowledge("Sexualidad y salud sexual", "Métodos anticonceptivos", "Existen métodos hormonales, dispositivos intrauterinos, implantes, barreras y métodos permanentes. Su eficacia, efectos y contraindicaciones varían. Un profesional de salud puede ayudar a elegir según antecedentes, preferencias y necesidad de protección frente a ITS.", listOf("implante", "diu", "pastillas", "inyeccion", "metodos anticonceptivos")),
    Knowledge("Sexualidad y salud sexual", "Respuesta sexual y comunicación", "No hay una respuesta sexual idéntica para todas las personas. Hablar de ritmo, límites, comodidad y preferencias mejora la comunicación. No existe obligación de realizar prácticas concretas ni de alcanzar el orgasmo.", listOf("respuesta sexual", "comunicacion", "ritmo", "preferencias")),
    Knowledge("Sexualidad y salud sexual", "Erección y cambios ocasionales", "La erección puede variar por estrés, cansancio, alcohol, medicamentos, salud vascular y contexto emocional. Un episodio ocasional no define la salud sexual. Si el problema es persistente o aparece de forma repentina junto con otros síntomas, consulta a un profesional.", listOf("ereccion", "disfuncion erectil", "impotencia", "pene")),
    Knowledge("Sexualidad y salud sexual", "Menstruación y variaciones", "La duración y cantidad del sangrado pueden variar entre personas y ciclos. Dolor incapacitante, sangrado muy abundante, desmayo, fiebre o posibilidad de embarazo con dolor intenso requieren valoración médica. Registra cambios para comentarlos en consulta.", listOf("menstruacion", "regla", "periodo", "sangrado")),
    Knowledge("Sexualidad y salud sexual", "Menopausia y sexualidad", "Durante la perimenopausia y menopausia pueden cambiar el deseo, la lubricación y la comodidad. Hay opciones para aliviar síntomas; la elección depende de antecedentes y riesgos individuales. Dolor o sangrado después de la menopausia deben evaluarse.", listOf("menopausia", "perimenopausia", "sequedad", "bochornos")),
    Knowledge("Salud y bienestar", "Uso responsable de medicamentos", "No cambies dosis ni combines medicamentos por una recomendación general de internet. Revisa el principio activo, posibles interacciones y las indicaciones del envase o profesional. Si sospechas una reacción grave, busca atención urgente.", listOf("medicamento", "dosis", "interacciones", "pastillas")),
    Knowledge("Ciencia y tecnología", "Cómo evaluar información en internet", "Comprueba quién publica, fecha, evidencia y posibles conflictos de interés. Contrasta afirmaciones importantes con varias fuentes fiables y distingue hechos, opiniones y publicidad. Una respuesta convincente no garantiza que sea verdadera.", listOf("fuentes fiables", "verificar", "desinformacion", "evidencia")),
    Knowledge("Educación e idiomas", "Método para resolver problemas", "Define qué se pregunta, anota los datos conocidos, separa el problema en pasos y comprueba el resultado. Si faltan datos, dilo antes de asumirlos. Explicar el procedimiento ayuda a detectar errores.", listOf("resolver problemas", "pasos", "razonamiento", "metodo")),
    Knowledge("Vida cotidiana", "Seguridad eléctrica básica", "Desconecta la energía antes de revisar un aparato y no trabajes en instalaciones energizadas. No uses cables dañados ni sobrecargues contactos. Para instalaciones fijas, humedad, chispas o dudas, llama a un electricista calificado.", listOf("electricidad", "cable", "contacto", "corto circuito")),
    Knowledge("Matemáticas", "Cómo calcular porcentajes", "Para calcular un porcentaje, convierte la cantidad porcentual a decimal y multiplícala por el total. Por ejemplo, 15% de 200 es 0.15 × 200 = 30. Para aumentar o descontar un porcentaje, suma o resta ese resultado al valor inicial.", listOf("porcentaje", "por ciento", "descuento", "iva", "propina")),
    Knowledge("Matemáticas", "Fracciones y equivalencias", "Una fracción representa partes iguales de un todo. Para sumar o restar fracciones, usa un denominador común; para multiplicarlas, multiplica numeradores y denominadores. Simplifica dividiendo ambos por un factor común.", listOf("fraccion", "numerador", "denominador", "simplificar")),
    Knowledge("Matemáticas", "Resolver ecuaciones lineales", "Una ecuación se mantiene equilibrada si haces la misma operación en ambos lados. Para resolver 3x + 5 = 20, resta 5 en ambos lados y divide entre 3: x = 5. Comprueba sustituyendo el resultado en la ecuación original.", listOf("ecuacion", "incognita", "despejar", "algebra")),
    Knowledge("Matemáticas", "Promedio, mediana y moda", "El promedio es la suma de los datos dividida entre su cantidad. La mediana es el valor central al ordenar los datos; la moda es el valor que más se repite. La mediana suele resistir mejor los valores extremos.", listOf("promedio", "media", "mediana", "moda", "estadistica")),
    Knowledge("Ciencia y tecnología", "Fuerza y movimiento", "Una fuerza puede cambiar la velocidad o dirección de un objeto. La segunda ley de Newton relaciona fuerza neta, masa y aceleración mediante F = m × a. La unidad de fuerza es el newton.", listOf("fuerza", "newton", "masa", "aceleracion", "movimiento")),
    Knowledge("Ciencia y tecnología", "Energía y conservación", "La energía puede transformarse de una forma a otra, por ejemplo de eléctrica a luminosa y térmica. En un sistema aislado la energía total se conserva, aunque parte pueda dispersarse como calor y ser menos útil para realizar trabajo.", listOf("energia", "conservacion", "calor", "trabajo")),
    Knowledge("Ciencia y tecnología", "Electricidad: voltaje, corriente y resistencia", "El voltaje es diferencia de potencial, la corriente es flujo de carga y la resistencia dificulta ese flujo. En un circuito resistivo simple, la ley de Ohm establece V = I × R. No manipules instalaciones eléctricas energizadas.", listOf("voltaje", "corriente", "resistencia", "ley de ohm", "circuito")),
    Knowledge("Ciencia y tecnología", "Fotosíntesis", "Durante la fotosíntesis, plantas, algas y algunas bacterias convierten energía luminosa en energía química. En las plantas, el proceso usa agua y dióxido de carbono para producir azúcares y liberar oxígeno; ocurre principalmente en los cloroplastos.", listOf("fotosintesis", "plantas", "cloroplasto", "dioxido de carbono")),
    Knowledge("Ciencia y tecnología", "ADN y genes", "El ADN almacena información hereditaria. Un gen es una región de ADN que contribuye a producir un producto funcional, como una proteína o un ARN. Los rasgos suelen depender de múltiples genes y del ambiente.", listOf("adn", "gen", "genes", "genetica", "herencia")),
    Knowledge("Ciencia y tecnología", "Sistema solar", "El sistema solar incluye el Sol, ocho planetas, planetas enanos, lunas, asteroides y cometas. Los planetas interiores son rocosos; Júpiter y Saturno son gigantes gaseosos, mientras Urano y Neptuno son gigantes helados.", listOf("sistema solar", "planetas", "sol", "jupiter", "saturno")),
    Knowledge("Ciencia y tecnología", "Cambio climático", "El calentamiento global actual se debe principalmente al aumento de gases de efecto invernadero por actividades humanas, especialmente la quema de combustibles fósiles y cambios de uso del suelo. Sus impactos incluyen olas de calor, cambios en lluvias y aumento del nivel del mar.", listOf("cambio climatico", "calentamiento global", "efecto invernadero", "emisiones")),
    Knowledge("Ciencia y tecnología", "Qué es la inteligencia artificial", "La inteligencia artificial reúne técnicas que permiten a sistemas informáticos realizar tareas como reconocer patrones, clasificar, predecir o generar contenido. Sus resultados dependen de datos, diseño y evaluación; puede equivocarse y no equivale por sí misma a comprensión humana.", listOf("inteligencia artificial", "ia", "machine learning", "aprendizaje automatico")),
    Knowledge("Tecnología", "Cómo funciona internet", "Internet conecta redes mediante protocolos comunes. Los dispositivos usan direcciones IP para comunicarse; DNS traduce nombres de dominio a direcciones. TCP ayuda a entregar datos de forma ordenada y HTTP o HTTPS se usan para transferir contenido web.", listOf("internet", "dns", "ip", "http", "https", "redes")),
    Knowledge("Tecnología", "Qué es una base de datos", "Una base de datos organiza información para consultarla, modificarla y mantenerla. Las bases relacionales usan tablas y relaciones; SQL permite consultar y actualizar sus registros. Las copias de seguridad y los permisos son esenciales para proteger los datos.", listOf("base de datos", "sql", "tabla", "registro", "postgres")),
    Knowledge("Tecnología", "Programación: variables y funciones", "Una variable guarda un valor que un programa puede usar. Una función agrupa instrucciones bajo un nombre, puede recibir parámetros y devolver un resultado. Separar un problema en funciones pequeñas facilita probar, entender y mantener el código.", listOf("programacion", "variable", "funcion", "codigo", "parametros")),
    Knowledge("Tecnología", "Bucles y condiciones", "Una condición permite ejecutar instrucciones según si una expresión es verdadera o falsa. Un bucle repite instrucciones mientras se cumpla una condición o recorre una colección. Define siempre cómo termina el bucle para evitar repeticiones infinitas.", listOf("bucle", "loop", "if", "condicion", "for", "while")),
    Knowledge("Tecnología", "Seguridad: phishing", "El phishing intenta engañar para obtener contraseñas, códigos o datos personales mediante mensajes o páginas falsas. Verifica el dominio, no abras adjuntos inesperados y entra a tus cuentas desde la aplicación o dirección oficial. Nunca compartas códigos de verificación.", listOf("phishing", "suplantacion", "estafa", "correo falso", "enlace")),
    Knowledge("Conocimiento general", "Diferencia entre hecho y opinión", "Un hecho puede comprobarse con evidencia; una opinión expresa una valoración o interpretación. Una afirmación puede mezclar ambos. Para evaluarla, identifica qué parte se puede verificar y busca fuentes independientes y confiables.", listOf("hecho", "opinion", "evidencia", "verificar")),
    Knowledge("Conocimiento general", "Cómo evaluar una fuente", "Revisa quién publica, qué experiencia tiene, cuándo se actualizó, qué pruebas presenta y si declara conflictos de interés. Contrasta datos importantes con fuentes independientes; popularidad y seguridad al hablar no garantizan exactitud.", listOf("fuente", "credibilidad", "investigar", "comprobar", "desinformacion")),
    Knowledge("Historia", "Cómo estudiar un acontecimiento histórico", "Para comprender un acontecimiento histórico, ubica cuándo y dónde ocurrió, identifica actores y causas, distingue consecuencias inmediatas y de largo plazo y compara fuentes de distintas perspectivas. Evita explicar procesos complejos con una sola causa.", listOf("historia", "acontecimiento", "causas", "consecuencias", "cronologia")),
    Knowledge("Geografía", "Latitud y longitud", "La latitud mide la posición al norte o sur del ecuador; la longitud mide la posición al este u oeste del meridiano de Greenwich. Juntas permiten ubicar lugares mediante coordenadas geográficas.", listOf("latitud", "longitud", "coordenadas", "ecuador", "meridiano")),
    Knowledge("Química", "Átomos, elementos y moléculas", "Un átomo es una unidad de un elemento químico. Los elementos se distinguen por su número de protones; una molécula está formada por dos o más átomos unidos químicamente. Los compuestos contienen átomos de distintos elementos en proporciones definidas.", listOf("atomo", "elemento", "molecula", "compuesto", "protones")),
    Knowledge("Química", "Enlaces químicos", "En un enlace iónico suelen transferirse electrones y se atraen iones de carga opuesta. En un enlace covalente los átomos comparten pares de electrones. La estructura del enlace influye en propiedades como estabilidad, solubilidad y conductividad.", listOf("enlace quimico", "ionico", "covalente", "electrones", "iones")),
    Knowledge("Química", "Ácidos, bases y escala de pH", "El pH describe la acidez o basicidad de una disolución acuosa. A 25 °C, un pH menor que 7 es ácido, 7 es neutro y mayor que 7 es básico. La escala es logarítmica: una unidad representa un cambio de diez veces en actividad de iones hidrógeno.", listOf("ph", "acido", "base", "alcalino", "escala")),
    Knowledge("Química", "Estados y cambios de la materia", "Los estados comunes son sólido, líquido y gas; el plasma aparece en condiciones de alta energía. Fusión, solidificación, vaporización, condensación y sublimación son cambios físicos: modifican el estado, no la identidad química de la sustancia.", listOf("materia", "solido", "liquido", "gas", "plasma", "fusion", "evaporacion")),
    Knowledge("Física", "Ondas y sonido", "Una onda transporta energía sin trasladar materia de forma neta. El sonido es una onda mecánica que necesita un medio material. La frecuencia se relaciona con el tono y la amplitud con la intensidad percibida; la velocidad depende del medio y sus condiciones.", listOf("ondas", "sonido", "frecuencia", "amplitud", "tono", "audio")),
    Knowledge("Física", "Calor y temperatura", "La temperatura se relaciona con el estado térmico de un sistema; el calor es energía transferida por una diferencia de temperatura. Puede transferirse por conducción, convección o radiación. No son conceptos equivalentes.", listOf("calor", "temperatura", "conduccion", "conveccion", "radiacion")),
    Knowledge("Biología", "La célula y sus partes", "La célula es la unidad básica de los seres vivos. La membrana regula el intercambio con el entorno; el citoplasma alberga procesos celulares y el ADN contiene información hereditaria. Las células eucariotas tienen núcleo; las procariotas no.", listOf("celula", "membrana", "citoplasma", "nucleo", "procariota", "eucariota")),
    Knowledge("Biología", "Sistema inmunitario", "El sistema inmunitario reconoce y combate agentes que pueden causar enfermedad. La inmunidad innata actúa de forma rápida y general; la adaptativa desarrolla respuestas específicas y memoria inmunológica. Las vacunas entrenan esa respuesta sin requerir padecer la infección natural.", listOf("sistema inmunitario", "inmunidad", "anticuerpos", "vacunas", "defensas")),
    Knowledge("Biología", "Ecosistemas y cadenas alimentarias", "Un ecosistema incluye organismos y factores físicos que interactúan. Los productores capturan energía, los consumidores se alimentan de otros organismos y los descomponedores reciclan nutrientes. Las redes alimentarias muestran múltiples relaciones, no una sola cadena simple.", listOf("ecosistema", "cadena alimentaria", "productores", "consumidores", "biodiversidad")),
    Knowledge("Salud y bienestar", "Sueño y aprendizaje", "El sueño favorece la atención, la regulación emocional y la consolidación de recuerdos. Mantener horarios regulares, reducir luz intensa antes de dormir y limitar cafeína por la tarde puede ayudar. Las necesidades varían con la edad y la persona.", listOf("sueno", "dormir", "memoria", "aprendizaje", "descanso")),
    Knowledge("Salud y bienestar", "Nutrición equilibrada", "Una alimentación equilibrada combina variedad de verduras y frutas, legumbres, cereales integrales, fuentes de proteína y grasas saludables, ajustadas a necesidades individuales. Ningún alimento aislado determina la salud; las condiciones médicas pueden requerir orientación profesional.", listOf("nutricion", "alimentacion", "dieta equilibrada", "proteina", "fibra")),
    Knowledge("Matemáticas", "Razones y proporciones", "Una razón compara dos cantidades mediante división. Una proporción afirma que dos razones son iguales. Para resolver problemas, identifica las unidades y comprueba si la relación es directa o inversa antes de aplicar una regla de tres.", listOf("razon", "proporcion", "regla de tres", "magnitudes", "directa", "inversa")),
    Knowledge("Matemáticas", "Probabilidad básica", "La probabilidad de un evento está entre 0 y 1, o entre 0% y 100%. Si todos los resultados son igualmente posibles, se calcula como casos favorables divididos entre casos posibles. En situaciones reales puede ser necesario estimarla con datos.", listOf("probabilidad", "azar", "evento", "casos favorables", "estadistica")),
    Knowledge("Finanzas personales", "Crear un presupuesto", "Un presupuesto registra ingresos y gastos durante un periodo. Separa necesidades, compromisos y gastos flexibles; compara lo planeado con lo real y reserva una cantidad para imprevistos si es posible. Ajusta el plan con datos reales, sin asumir que todos los ingresos son estables.", listOf("presupuesto", "ingresos", "gastos", "ahorro", "finanzas personales")),
    Knowledge("Finanzas personales", "Interés simple y compuesto", "El interés simple se calcula sobre el capital inicial. El compuesto se calcula sobre el capital más los intereses acumulados de periodos anteriores. Antes de comparar créditos o ahorros, revisa tasa, periodicidad, comisiones, plazo y costo total.", listOf("interes simple", "interes compuesto", "capital", "tasa", "credito", "ahorro")),
    Knowledge("Finanzas personales", "Inflación y poder adquisitivo", "La inflación es un aumento generalizado y sostenido de precios. Cuando los precios suben más rápido que los ingresos, el mismo dinero compra menos. Para comparar precios en el tiempo, considera el cambio del nivel general de precios, no un producto aislado.", listOf("inflacion", "precios", "poder adquisitivo", "economia")),
    Knowledge("Tecnología", "Copias de seguridad 3-2-1", "Una estrategia común conserva tres copias de los datos, en dos tipos de soporte y una fuera del sitio principal. Comprueba periódicamente que las copias se puedan restaurar; una copia que nunca se ha probado puede fallar cuando más se necesita.", listOf("backup", "respaldo", "copia de seguridad", "restaurar", "datos")),
    Knowledge("Pensamiento crítico", "Correlación y causalidad", "Dos variables correlacionadas cambian juntas, pero eso no demuestra que una cause la otra. Puede existir una tercera variable o una coincidencia. Para sostener causalidad se necesita un diseño de estudio y evidencia que descarte explicaciones alternativas.", listOf("correlacion", "causalidad", "causa", "efecto", "estadistica")),
    Knowledge("Mundo DJ", "Ganancia por etapas y margen digital", "La ganancia por etapas consiste en ajustar niveles en cada punto de la cadena de audio para evitar ruido y saturación. Deja margen antes del máximo digital, revisa medidores de entrada, canales y master y escucha a volumen moderado; subir todos los controles no produce más calidad.", listOf("gain staging", "ganancia por etapas", "headroom", "margen digital", "clipping", "niveles")),

    Knowledge("Mundo DJ", "Estructura de una canción electrónica", "Identifica intro, construcción, breakdown, drop, desarrollo y outro. No todas las canciones siguen la misma forma: escucha cambios de energía y fraseo antes de decidir dónde mezclar. Usa puntos cue para localizar secciones útiles.", listOf("intro", "build up", "breakdown", "drop", "outro", "estructura electronica")),
    Knowledge("Mundo DJ", "Ajuste de latencia de audio", "La latencia es el retraso entre una acción y el sonido que escuchas. Un búfer pequeño reduce el retraso pero exige más al procesador; uno grande suele ser más estable pero aumenta la latencia. Ajusta el búfer según la capacidad del equipo y comprueba que no haya chasquidos.", listOf("latencia", "buffer", "retardo", "audio")),
    Knowledge("Mundo DJ", "Frecuencia de muestreo y profundidad de bits", "La frecuencia de muestreo indica cuántas mediciones por segundo se toman de una señal; la profundidad de bits determina la resolución de amplitud. Usa ajustes compatibles con tu interfaz y proyecto. Convertir varias veces un archivo con pérdida no recupera información original.", listOf("frecuencia de muestreo", "sample rate", "bits", "profundidad", "wav")),
    Knowledge("Mundo DJ", "Compás, pulso y síncopa", "El pulso es la referencia regular que se siente al escuchar música; el compás agrupa pulsos y la síncopa acentúa partes débiles o inesperadas. En muchos estilos de baile se usa compás de cuatro tiempos, pero conviene contar y escuchar en vez de asumirlo.", listOf("pulso", "compas", "sincopa", "ritmo", "cuatro tiempos")),
    Knowledge("Mundo DJ", "Escala musical mayor y menor", "Una escala organiza notas alrededor de una tónica. La escala mayor suele percibirse más luminosa y la menor suele tener un carácter distinto, aunque la emoción depende del contexto, tempo, timbre y armonía. Aprende a identificar la tónica y practica con un instrumento o teclado.", listOf("escala mayor", "escala menor", "tonica", "notas", "musica")),
    Knowledge("Mundo DJ", "Ecualizador paramétrico", "Un ecualizador paramétrico permite elegir frecuencia central, ganancia y ancho de banda o Q. Haz primero ajustes pequeños y escucha en contexto; recortar resonancias molestas suele ser más transparente que aumentar muchas bandas. Evita ecualizar solo mirando la pantalla.", listOf("ecualizador parametrico", "frecuencia", "q", "ganancia", "eq")),
    Knowledge("Mundo DJ", "Monitores y acústica del espacio", "La posición de monitores, paredes y superficies reflectantes cambia lo que escuchas. Forma un triángulo aproximado entre ambos monitores y tu posición, colócalos a una altura adecuada y revisa el sonido desde varios puntos. No uses volumen excesivo para compensar una sala problemática.", listOf("monitores", "acustica", "estudio", "altavoces", "posicion")),
    Knowledge("Sexualidad y salud sexual", "Excitación y respuesta corporal", "La excitación puede incluir cambios de flujo sanguíneo, sensibilidad, lubricación o erección, pero las respuestas físicas no siempre coinciden con el deseo ni significan consentimiento. Cada cuerpo responde de manera diferente y no existe una reacción obligatoria.", listOf("excitacion", "ereccion", "lubricacion", "respuesta corporal")),
    Knowledge("Sexualidad y salud sexual", "Disfunción eréctil: información general", "La dificultad persistente para lograr o mantener una erección puede relacionarse con circulación, diabetes, medicamentos, estrés, sueño u otros factores. Es frecuente y tratable; una evaluación médica ayuda a identificar la causa. No suspendas medicamentos ni uses productos no regulados por tu cuenta.", listOf("disfuncion erectil", "ereccion", "impotencia", "salud sexual")),
    Knowledge("Sexualidad y salud sexual", "Ciclo menstrual y variación", "El ciclo menstrual se cuenta desde el primer día de sangrado hasta el día anterior al siguiente periodo. Su duración y síntomas pueden variar; la ovulación no ocurre siempre el mismo día. Un registro ayuda a reconocer patrones, pero no predice con certeza la fertilidad.", listOf("ciclo menstrual", "menstruacion", "ovulacion", "periodo", "regla")),
    Knowledge("Sexualidad y salud sexual", "Embarazo: cuándo hacer una prueba", "Las pruebas detectan la hormona hCG. Una prueba de orina suele ser más fiable desde el primer día de retraso menstrual; si no sabes cuándo esperar el periodo, sigue las indicaciones del producto y considera realizarla al menos 21 días después de la relación de riesgo. Busca atención si hay dolor intenso o sangrado abundante.", listOf("embarazo", "prueba embarazo", "retraso", "hcg")),
    Knowledge("Sexualidad y salud sexual", "Infecciones de transmisión sexual y síntomas", "Algunas ITS pueden causar secreción, ardor al orinar, lesiones o dolor, pero muchas no presentan síntomas. No es posible confirmar una infección solo por apariencia. Evita relaciones sin barrera hasta recibir orientación y pruebas; no uses antibióticos sin indicación profesional.", listOf("its sintomas", "ardor", "secrecion", "llagas", "infeccion sexual")),
    Knowledge("Sexualidad y salud sexual", "Consentimiento y consumo de alcohol", "Una persona muy intoxicada, dormida o inconsciente no puede dar un consentimiento válido. Si hay dudas sobre la capacidad de decidir, detén la actividad y prioriza seguridad. El consentimiento debe ser libre y puede retirarse en cualquier momento.", listOf("alcohol", "intoxicacion", "consentimiento", "inconsciente")),
    Knowledge("Educación e idiomas", "Cómo aprender vocabulario en otro idioma", "Aprende palabras dentro de frases y situaciones, no solo como listas aisladas. Practica recordar la palabra antes de mirar la respuesta, escucha su pronunciación y repásala en intervalos. Prioriza vocabulario frecuente y úsalo en mensajes o conversaciones sencillas.", listOf("vocabulario", "idiomas", "aprender palabras", "pronunciacion")),
    Knowledge("Educación e idiomas", "Diferencia entre traducción literal y natural", "La traducción literal conserva palabras y estructuras, pero puede sonar extraña o cambiar el sentido. Una traducción natural transmite intención, registro y contexto. Revisa expresiones idiomáticas, género, tiempos verbales y a quién va dirigido el mensaje.", listOf("traduccion", "literal", "natural", "idioma", "expresiones")),
    Knowledge("Historia", "Causas y consecuencias de una revolución", "Para estudiar una revolución, distingue causas estructurales, detonantes inmediatos, grupos participantes y objetivos distintos. Analiza cambios políticos, sociales y económicos, además de continuidades y consecuencias no previstas. Evita reducir un proceso histórico a un solo héroe o una sola causa.", listOf("revolucion", "causas", "consecuencias", "historia")),
    Knowledge("Conocimiento general", "Método científico y revisión de hipótesis", "El método científico plantea preguntas, formula hipótesis comprobables, recoge datos y compara resultados con explicaciones alternativas. Una hipótesis puede modificarse o rechazarse si la evidencia no la respalda. Los resultados deben poder revisarse y, cuando sea posible, reproducirse.", listOf("metodo cientifico", "hipotesis", "experimento", "evidencia")),
    Knowledge("Conocimiento general", "Diferencia entre opinión, evidencia y conclusión", "Una opinión expresa una valoración; la evidencia son datos u observaciones relevantes; una conclusión interpreta la evidencia para responder una pregunta. Una buena conclusión explica sus límites y no afirma más de lo que los datos permiten.", listOf("opinion", "evidencia", "conclusion", "argumento")),
    Knowledge("Tecnología", "Cómo diagnosticar una falla tecnológica", "Describe el síntoma exacto, cuándo comenzó y qué cambió antes de aparecer. Reproduce el problema, revisa energía, conexiones, permisos y mensajes de error, cambia una variable a la vez y registra el resultado. Haz copia de seguridad antes de acciones que puedan borrar datos.", listOf("diagnosticar", "fallas", "error", "solucionar", "problema tecnico")),
    Knowledge("Vida cotidiana", "Cómo leer una etiqueta de alimentos", "Revisa tamaño de porción, energía, azúcares, sodio, grasas, fibra e ingredientes. Compara productos usando la misma cantidad y recuerda que la lista de ingredientes aparece en orden aproximado de mayor a menor peso. Las necesidades cambian según la persona.", listOf("etiqueta", "alimentos", "nutricion", "ingredientes", "sodio")),
    Knowledge("Finanzas personales", "Costo total de un crédito", "Para comparar créditos revisa tasa anual, CAT cuando aplique, comisiones, seguros obligatorios, plazo, pagos y penalizaciones. Una mensualidad baja puede implicar pagar más durante más tiempo. Compara el monto total a pagar y verifica las condiciones por escrito.", listOf("credito", "cat", "costo total", "mensualidad", "comisiones")),
    Knowledge("Ciencia y tecnología", "Cómo evaluar una afirmación científica", "Comprueba si la afirmación se apoya en estudios revisados, si el tamaño de muestra y el método son adecuados y si otros equipos han obtenido resultados similares. Distingue estudios preliminares, revisiones sistemáticas y consenso científico; un titular no sustituye al estudio.", listOf("estudio cientifico", "revision", "muestra", "consenso", "investigacion")),
Knowledge("Mundo DJ", "Tempo y compás irregular", "No toda la música usa cuatro pulsos por compás. Aprende a reconocer compases como 3/4, 6/8 y 5/4 contando acentos y subdivisiones. Para mezclar, identifica dónde se repiten las frases y no fuerces una cuadrícula de cuatro tiempos.", listOf("compas irregular", "tres cuartos", "seis octavos", "cinco cuartos", "metricas")),
    Knowledge("Mundo DJ", "Alineación de fase y polaridad", "Dos señales similares pueden reforzarse o cancelarse parcialmente si llegan desfasadas. La polaridad invierte la forma de onda; la fase describe su posición en el ciclo. Comprueba conexiones, colocación de altavoces y escucha en mono cuando el sonido pierde graves.", listOf("fase", "polaridad", "cancelacion", "mono", "audio")),
    Knowledge("Mundo DJ", "Limitador y techo de salida", "Un limitador restringe picos por encima de un umbral y puede ayudar a controlar la salida, pero no corrige una mezcla mal equilibrada. Ajusta el techo dejando margen, vigila la reducción de ganancia y evita limitar en exceso porque puede generar distorsión y fatiga.", listOf("limitador", "limiter", "ceiling", "techo", "picos")),
    Knowledge("Mundo DJ", "Sidechain en producción", "La compresión sidechain usa una señal de control para modificar otra. Por ejemplo, el bombo puede activar una reducción breve en el bajo para despejar espacio rítmico. Ajusta umbral, ataque y recuperación al tempo; no es obligatorio usarlo en todas las mezclas.", listOf("sidechain", "ducking", "bombo", "bajo", "compresion")),
    Knowledge("Mundo DJ", "Reproducción y formatos de audio", "WAV y AIFF suelen almacenar audio PCM sin pérdida; FLAC comprime sin perder información y MP3 o AAC usan compresión con pérdida. La calidad final depende también de la fuente y la codificación. Conserva un máster sin pérdida y exporta según el uso.", listOf("wav", "aiff", "flac", "mp3", "aac", "codec")),
    Knowledge("Mundo DJ", "MIDI: velocity y cuantización", "La velocidad MIDI suele representar la intensidad de cada nota, aunque el instrumento decide cómo responde. La cuantización acerca eventos a una cuadrícula temporal; úsala con moderación para conservar el groove y la interpretación humana.", listOf("velocity", "cuantizacion", "midi", "groove", "notas")),
    Knowledge("Mundo DJ", "Diseño de sonido con sintetizadores", "Un sintetizador puede combinar osciladores, filtros, envolventes y moduladores. La envolvente ADSR describe ataque, caída, sostenimiento y liberación. Cambiar forma de onda, filtro y envolvente modifica el timbre; ajusta un parámetro a la vez y escucha el resultado.", listOf("sintetizador", "adsr", "oscilador", "filtro", "sound design")),
    Knowledge("Sexualidad y salud sexual", "Métodos anticonceptivos: panorama", "Existen métodos de barrera, hormonales, dispositivos intrauterinos, implantes y métodos permanentes. Su eficacia, duración, contraindicaciones y protección frente a ITS son diferentes. El preservativo ayuda a reducir el riesgo de ITS; para elegir método considera salud, preferencias y orientación clínica.", listOf("metodos anticonceptivos", "implante", "diu", "pildora", "anticonceptivos")),
    Knowledge("Sexualidad y salud sexual", "Prevención combinada del VIH", "La prevención del VIH puede combinar preservativos, pruebas, tratamiento antirretroviral y PrEP para personas con indicación. La PEP es una intervención urgente después de una posible exposición y debe iniciarse cuanto antes, dentro del plazo clínico recomendado. Un servicio de salud puede valorar cada situación.", listOf("vih", "prep", "pep", "prevencion", "exposicion")),
    Knowledge("Sexualidad y salud sexual", "PrEP y PEP: diferencia", "La PrEP se utiliza antes de posibles exposiciones al VIH como prevención continuada o según pautas aprobadas. La PEP se considera después de una exposición posible y es urgente: debe evaluarse de inmediato por un servicio médico. Ninguna de las dos previene otras ITS ni el embarazo.", listOf("prep", "pep", "profilaxis", "vih", "post exposicion")),
    Knowledge("Sexualidad y salud sexual", "Vacunas relacionadas con salud sexual", "Las vacunas contra el VPH y la hepatitis B pueden prevenir infecciones importantes. La edad, dosis y disponibilidad dependen del esquema sanitario local y antecedentes personales. Consulta un centro de salud para revisar si te corresponden; la vacunación no sustituye pruebas ni preservativos.", listOf("vacuna vph", "papiloma", "hepatitis b", "vacunas sexuales")),
    Knowledge("Sexualidad y salud sexual", "VPH: información básica", "El virus del papiloma humano es frecuente y algunos tipos pueden causar verrugas o ciertos cánceres. Muchas infecciones desaparecen sin tratamiento, pero la vacunación y los controles recomendados reducen riesgos. Una lesión no permite diagnosticar el tipo de VPH; consulta a un profesional.", listOf("vph", "papiloma humano", "verrugas genitales", "cuello uterino")),
    Knowledge("Sexualidad y salud sexual", "Consentimiento y comunicación de límites", "Antes de una actividad íntima, hablen de límites, protección y señales para detenerse. El consentimiento debe ser específico para cada actividad y mantenerse durante ella. Si alguien duda, se queda inmóvil o parece incómodo, pausa y pregunta sin presionar.", listOf("limites sexuales", "hablar de sexo", "consentimiento", "comunicacion")),
    Knowledge("Sexualidad y salud sexual", "Cambios sexuales y medicamentos", "Algunos medicamentos y condiciones de salud pueden influir en deseo, erección, lubricación u orgasmo. No suspendas ni cambies una dosis por tu cuenta. Si notas un cambio después de iniciar un tratamiento, coméntalo con quien lo prescribió; puede haber alternativas.", listOf("medicamentos", "libido", "efectos secundarios", "deseo sexual")),
    Knowledge("Biología", "Microbioma humano", "El microbioma es el conjunto de microorganismos y sus genes que habitan distintas partes del cuerpo. Su composición varía según lugar, dieta, edad y ambiente. No todos los microbios son dañinos; evita interpretar pruebas comerciales aisladas como diagnósticos médicos.", listOf("microbioma", "microbiota", "bacterias", "intestino")),
    Knowledge("Biología", "Evolución por selección natural", "La selección natural ocurre cuando diferencias heredables influyen en supervivencia o reproducción en un ambiente. Las poblaciones cambian a lo largo de generaciones; los individuos no evolucionan porque lo necesiten. Mutación, deriva genética y flujo génico también contribuyen a la evolución.", listOf("evolucion", "seleccion natural", "adaptacion", "deriva genetica")),
    Knowledge("Física", "Electricidad: voltaje, corriente y resistencia", "El voltaje es diferencia de potencial, la corriente es flujo de carga y la resistencia se opone al paso de corriente. En un circuito resistivo simple, la ley de Ohm relaciona estas magnitudes: V = I × R. Desconecta la energía antes de manipular instalaciones.", listOf("voltaje", "corriente", "resistencia", "ley de ohm", "electricidad")),
    Knowledge("Física", "Potencia y consumo eléctrico", "La potencia eléctrica se mide en watts y expresa la rapidez de transferencia de energía. En un caso simple, P = V × I. La energía consumida depende de potencia y tiempo; revisa la etiqueta del aparato y nunca excedas la capacidad de contactos o extensiones.", listOf("watts", "potencia", "consumo electrico", "kilowatt hora", "kwh")),
    Knowledge("Matemáticas", "Porcentaje de aumento y descuento", "Para calcular un aumento porcentual, multiplica la cantidad inicial por 1 más la tasa decimal. Para un descuento, multiplica por 1 menos la tasa. Convierte el porcentaje a decimal y verifica el resultado con una estimación para detectar errores.", listOf("porcentaje", "aumento", "descuento", "por ciento")),
    Knowledge("Matemáticas", "Media, mediana y valores atípicos", "La media suma los valores y divide entre la cantidad; la mediana es el valor central al ordenar los datos. Los valores extremos pueden desplazar mucho la media, mientras que la mediana suele ser más resistente. Elige la medida según la distribución.", listOf("media", "mediana", "promedio", "valores atipicos", "estadistica")),
    Knowledge("Tecnología", "Wi-Fi: frecuencia de 2.4 y 5 GHz", "La banda de 2.4 GHz suele alcanzar mayor distancia y atravesar obstáculos mejor, pero puede estar más congestionada. La de 5 GHz suele ofrecer más capacidad a corta distancia y pierde señal más rápido con obstáculos. Elige según cobertura, interferencia y compatibilidad del dispositivo.", listOf("wifi", "2.4 ghz", "5 ghz", "router", "senal")),
    Knowledge("Tecnología", "Cifrado y HTTPS", "HTTPS protege la conexión entre navegador y sitio mediante cifrado TLS y ayuda a verificar el servidor. No garantiza que el sitio sea honesto ni que el contenido sea verdadero. Comprueba el dominio y desconfía de solicitudes inesperadas de contraseñas o pagos.", listOf("https", "tls", "cifrado", "certificado", "seguridad web")),
    Knowledge("Pensamiento crítico", "Sesgo de confirmación", "El sesgo de confirmación lleva a buscar o interpretar información de forma que favorezca lo que ya creemos. Para reducirlo, busca deliberadamente evidencia contraria, define qué resultado cambiaría tu opinión y compara fuentes con métodos distintos.", listOf("sesgo de confirmacion", "sesgos", "pensamiento critico", "evidencia contraria")),
    Knowledge("Geografía", "Clima y tiempo atmosférico", "El tiempo describe condiciones de la atmósfera en un momento y lugar; el clima resume patrones observados durante periodos largos. Un día frío no refuta una tendencia de calentamiento global, porque tiempo y clima operan en escalas distintas.", listOf("clima", "tiempo atmosferico", "meteorologia", "temperatura")),
    Knowledge("Finanzas personales", "Fondo para imprevistos", "Un fondo de emergencia reserva dinero accesible para gastos inesperados o pérdida temporal de ingresos. La cantidad adecuada depende de estabilidad laboral, gastos esenciales y responsabilidades. Empieza con una meta pequeña y evita invertir el dinero que podrías necesitar pronto en activos volátiles.", listOf("fondo emergencia", "imprevistos", "ahorro emergencia", "liquidez")),
    Knowledge("Mundo DJ", "Estructura de frase musical", "Una frase musical es un grupo organizado de compases que suele terminar en un cambio reconocible, como la entrada de voces, un nuevo instrumento o un drop. Cuenta bloques de 8, 16 o 32 compases y prepara las transiciones para que los cambios importantes coincidan.", listOf("fraseo", "phrasing", "compases", "transicion dj")),
    Knowledge("Mundo DJ", "Ajuste fino de beatmatching", "Después de igualar los BPM, escucha si los golpes se separan poco a poco. Si se adelanta la pista entrante, corrige suavemente su jog o pitch; evita movimientos bruscos y vuelve a comprobar después de varios compases.", listOf("beatmatching avanzado", "desfase", "sincronizacion", "pitch bend")),
    Knowledge("Mundo DJ", "Ganancia y headroom", "Ajusta la ganancia de cada canal para que los picos no saturen la entrada del mezclador. Conserva margen antes de llegar a 0 dBFS; subir el máster no corrige una señal que ya está recortada en un canal.", listOf("gain", "headroom", "nivel", "preamplificador", "clip")),
    Knowledge("Mundo DJ", "Compresión de audio", "Un compresor reduce la diferencia entre partes fuertes y suaves cuando la señal supera un umbral. Ratio, ataque, liberación y knee determinan cómo actúa. Un ataque demasiado rápido puede quitar pegada; escucha el volumen igualado al comparar el efecto.", listOf("compresor", "compression", "ratio", "threshold", "attack", "release")),
    Knowledge("Mundo DJ", "Sidechain en producción musical", "El sidechain hace que un procesador responda a otra señal. En la técnica común de ducking, el bombo activa la compresión de bajo o sintetizador para dejar espacio rítmico. Ajusta la reducción con moderación para evitar bombeo no deseado.", listOf("sidechain", "ducking", "bombo", "compresion")),
    Knowledge("Mundo DJ", "Monitoreo con audífonos", "Usa la preescucha para preparar la siguiente pista sin enviarla al público. Comprueba el cue, el nivel de audífonos y el balance entre mezcla y preescucha. Mantén un volumen seguro y evita compensar un entorno ruidoso subiendo demasiado.", listOf("cue", "preescucha", "audifonos dj", "monitor")),
    Knowledge("Mundo DJ", "Formatos de audio sin pérdida", "WAV y AIFF suelen almacenar audio PCM sin compresión; FLAC comprime sin perder información. MP3 y AAC usan compresión con pérdida. Para archivar o producir, conserva una fuente sin pérdida; convertir un MP3 a WAV no recupera datos descartados.", listOf("wav", "aiff", "flac", "mp3", "aac", "lossless")),
    Knowledge("Mundo DJ", "MIDI no es audio", "MIDI transmite instrucciones musicales como notas, duración, velocidad y controles; no contiene por sí mismo el sonido de un instrumento. Para escucharlo, se necesita un sintetizador, instrumento virtual o módulo que interprete esos mensajes.", listOf("midi", "nota midi", "velocity", "instrumento virtual")),
    Knowledge("Mundo DJ", "Automatización en mezcla", "La automatización registra cambios de parámetros a lo largo del tiempo, como volumen, filtro, panorama o efecto. Dibuja movimientos graduales y revisa que no provoquen saltos de nivel ni saturación.", listOf("automation", "automatizacion", "filtro", "panorama")),
    Knowledge("Sexualidad y salud sexual", "Anatomía sexual y variación corporal", "Los cuerpos presentan variaciones normales en tamaño, forma, sensibilidad y respuesta. La apariencia externa no permite determinar la salud, la experiencia ni la capacidad sexual de una persona. Dolor, lesiones o cambios nuevos persistentes merecen valoración sanitaria.", listOf("anatomia", "genitales", "variacion corporal", "salud sexual")),
    Knowledge("Sexualidad y salud sexual", "Dolor durante las relaciones", "El dolor sexual no debe considerarse algo que haya que soportar. Puede relacionarse con irritación, infección, sequedad, tensión muscular, condiciones ginecológicas o urológicas y factores emocionales. Detener la actividad dolorosa y buscar evaluación profesional ayuda a identificar la causa.", listOf("dispareunia", "dolor sexual", "dolor durante sexo", "sequedad")),
    Knowledge("Sexualidad y salud sexual", "Lubricación y comodidad", "La lubricación puede variar con la excitación, hormonas, medicamentos, estrés y etapa de vida. Un lubricante compatible con preservativos puede reducir fricción; los productos a base de aceite pueden dañar preservativos de látex. Si hay irritación persistente, suspende el producto.", listOf("lubricante", "lubricacion", "friccion", "preservativo latex")),
    Knowledge("Sexualidad y salud sexual", "Orgasmo y respuesta individual", "El orgasmo es una experiencia variable y no es obligatorio para que una relación sea satisfactoria. Algunas personas no lo alcanzan siempre o no lo buscan. La comunicación, el consentimiento y el bienestar importan más que cumplir una expectativa o un tiempo determinado.", listOf("orgasmo", "anorgasmia", "respuesta sexual", "placer")),
    Knowledge("Sexualidad y salud sexual", "Pruebas de ITS y ventanas diagnósticas", "El momento adecuado para una prueba depende de la infección, el tipo de prueba y la fecha de exposición. Una prueba demasiado temprana puede no detectar una infección reciente. Consulta el periodo ventana específico con un servicio de salud y pregunta si hace falta repetirla.", listOf("prueba its", "periodo ventana", "deteccion", "tamizaje")),
    Knowledge("Sexualidad y salud sexual", "Preservativos: uso correcto", "Revisa fecha y empaque, abre sin objetos cortantes, coloca el preservativo antes del contacto genital y usa uno nuevo en cada acto. Deja espacio en la punta, desenrolla hasta la base y sujeta el borde al retirarlo. No uses dos preservativos a la vez.", listOf("condon", "preservativo", "uso correcto", "sexo seguro")),
    Knowledge("Ciencia y tecnología", "Correlación y causalidad", "Dos variables correlacionadas cambian juntas, pero eso no demuestra que una cause la otra. Puede existir una tercera variable o una coincidencia. Para sostener causalidad se necesitan diseños y evidencias que descarten explicaciones alternativas.", listOf("correlacion", "causalidad", "causa efecto", "estadistica")),
    Knowledge("Ciencia y tecnología", "Cómo leer un estudio científico", "Identifica la pregunta, el diseño, el tamaño y selección de la muestra, las medidas, los resultados y las limitaciones. Distingue significación estadística de importancia práctica y revisa si otros estudios independientes reproducen los hallazgos.", listOf("estudio cientifico", "investigacion", "muestra", "metodologia", "evidencia")),
    Knowledge("Ciencia y tecnología", "Probabilidad y riesgo absoluto", "Una reducción relativa del riesgo puede sonar grande aunque el cambio absoluto sea pequeño. Compara la frecuencia antes y después en el mismo periodo y población. Por ejemplo, pasar de 2 casos por 100 a 1 por 100 reduce el riesgo relativo 50%, pero el absoluto 1 punto porcentual.", listOf("riesgo absoluto", "riesgo relativo", "probabilidad", "estadistica")),
    Knowledge("Ciencia y tecnología", "Energía y potencia eléctrica", "La potencia indica la rapidez con que se usa o transfiere energía y se mide en watts. La energía consumida depende de potencia y tiempo: kilowatts multiplicados por horas dan kilowatt-hora. Un aparato de 1000 W funcionando una hora consume 1 kWh.", listOf("watt", "watts", "kilowatt hora", "kwh", "consumo electrico")),
    Knowledge("Ciencia y tecnología", "Memoria RAM y almacenamiento", "La RAM guarda temporalmente los datos que usan los programas mientras funcionan y se borra al apagar. El almacenamiento SSD o disco conserva archivos y aplicaciones. Más RAM ayuda con multitarea; un SSD suele mejorar arranque y carga, pero cumplen funciones distintas.", listOf("ram", "memoria", "ssd", "disco duro", "almacenamiento")),
    Knowledge("Ciencia y tecnología", "CPU y GPU", "La CPU ejecuta instrucciones generales y coordina tareas del sistema. La GPU está optimizada para procesar muchas operaciones en paralelo, útil en gráficos, video y ciertos cálculos de IA. Una no reemplaza por completo a la otra.", listOf("cpu", "gpu", "procesador", "tarjeta grafica")),
    Knowledge("Ciencia y tecnología", "Copias de seguridad 3-2-1", "La regla 3-2-1 recomienda mantener tres copias de los datos, en dos tipos de soporte y una fuera del lugar principal. Comprueba periódicamente que puedas restaurar los archivos; una copia que nunca se ha probado puede fallar cuando más se necesita.", listOf("backup", "respaldo", "copia seguridad", "regla 321")),
    Knowledge("Ciencia y tecnología", "Cifrado y hash", "El cifrado transforma datos para que solo quien tenga la clave adecuada pueda leerlos; es reversible con la clave. Un hash produce una huella de longitud fija y no está diseñado para recuperar el contenido original. Las contraseñas deben almacenarse con funciones de hash resistentes y sal.", listOf("encriptacion", "cifrado", "hash", "contraseñas", "sal")),
    Knowledge("Educación e idiomas", "Aprendizaje con recuperación activa", "Intentar recordar una idea sin mirar los apuntes fortalece el aprendizaje más que releerla repetidamente. Después comprueba la respuesta, corrige errores y repite en sesiones espaciadas. Combina preguntas, ejemplos y explicación con tus propias palabras.", listOf("memoria", "estudio", "recuperacion activa", "repaso espaciado")),
    Knowledge("Educación e idiomas", "Cómo aprender vocabulario", "Aprende palabras dentro de frases y situaciones, no solo como listas aisladas. Escucha su pronunciación, crea ejemplos propios y repásalas en intervalos crecientes. Distingue significado, registro formal o informal y colocaciones frecuentes.", listOf("vocabulario", "idiomas", "pronunciacion", "frases")),
    Knowledge("Historia y sociedad", "Evaluar fuentes históricas", "Compara quién produjo una fuente, cuándo, para qué público y con qué propósito. Distingue testimonios directos, documentos oficiales e interpretaciones posteriores. Contrastar fuentes independientes ayuda a detectar sesgos y vacíos.", listOf("fuentes historicas", "historia", "sesgo", "documentos")),
    Knowledge("Finanzas personales", "Interés compuesto", "El interés compuesto se calcula sobre el capital inicial y los intereses acumulados. El resultado depende de tasa, frecuencia de capitalización, tiempo, comisiones e impuestos. Una tasa nominal no siempre equivale al rendimiento efectivo que recibirás o pagarás.", listOf("interes compuesto", "capitalizacion", "rendimiento", "ahorro")),
    Knowledge("Finanzas personales", "Costo total de un crédito", "Para comparar créditos revisa el costo total, tasa, comisiones, seguros obligatorios, plazo y penalizaciones, no solo la mensualidad. Una mensualidad baja puede implicar pagar durante más tiempo y terminar desembolsando mucho más.", listOf("credito", "costo total", "mensualidad", "comisiones", "deuda")),
    Knowledge("Vida cotidiana", "Diagnóstico ordenado de fallas", "Describe el síntoma, cuándo comenzó y qué cambió antes de aparecer. Reproduce el problema, prueba una variable a la vez y registra el resultado. Antes de reiniciar o restablecer, respalda datos y evita acciones que puedan causar pérdida irreversible.", listOf("solucion problemas", "diagnostico", "reparacion", "fallas")),
    Knowledge("Creatividad", "Proceso creativo iterativo", "Divide un proyecto creativo en borrador, prueba, retroalimentación y revisión. Define primero el objetivo y las restricciones; después genera varias alternativas y evalúalas con criterios claros. Iterar permite mejorar sin confundir la primera idea con la única opción.", listOf("creatividad", "iteracion", "proceso creativo", "revision")),
    Knowledge("Ciencia", "Diferencia entre masa y peso", "La masa mide cuánta materia tiene un objeto y suele expresarse en kilogramos. El peso es la fuerza gravitatoria sobre esa masa y se mide en newtons. La masa permanece prácticamente igual al cambiar de planeta, pero el peso cambia con la gravedad.", listOf("masa", "peso", "gravedad", "newton")),
    Knowledge("Ciencia", "Densidad y flotación", "La densidad es la masa dividida entre el volumen. Un objeto tiende a flotar en un fluido cuando su densidad media es menor que la del fluido; la forma y el aire atrapado también pueden cambiar la densidad media del objeto.", listOf("densidad", "flotar", "volumen", "masa")),
    Knowledge("Ciencia", "Presión atmosférica", "La presión es fuerza por unidad de área. La presión atmosférica se debe al peso del aire y normalmente disminuye al aumentar la altitud. El tiempo meteorológico también depende de diferencias de presión y del movimiento del aire.", listOf("presion", "atmosfera", "altitud", "aire")),
    Knowledge("Ciencia", "pH y escala logarítmica", "El pH describe la actividad de los iones hidrógeno en una disolución. En condiciones habituales, un pH menor que 7 es ácido, 7 es neutro y mayor que 7 es básico. La escala es logarítmica: una unidad representa un cambio de diez veces en actividad de hidrógeno.", listOf("ph", "acido", "base", "alcalino", "logaritmo")),
    Knowledge("Ciencia", "Conservación de la energía", "La energía no se crea ni se destruye en un sistema aislado: se transforma o transfiere. En procesos reales parte de la energía útil suele dispersarse como calor, por lo que conservar energía no significa que toda permanezca disponible para realizar trabajo.", listOf("energia", "conservacion", "calor", "trabajo")),
    Knowledge("Ciencia", "ADN, genes y cromosomas", "El ADN almacena información hereditaria. Un gen es una región de ADN que contribuye a producir un producto funcional, como un ARN o una proteína. Los cromosomas son estructuras organizadas de ADN y proteínas; no todos los rasgos dependen de un solo gen.", listOf("adn", "gen", "cromosoma", "herencia")),
    Knowledge("Ciencia", "Vacunas y memoria inmunitaria", "Las vacunas entrenan al sistema inmunitario para reconocer un agente o parte de él y responder con mayor rapidez en una exposición futura. La protección varía según vacuna, persona y enfermedad; ninguna vacuna ofrece protección absoluta.", listOf("vacuna", "inmunidad", "anticuerpos", "sistema inmunitario")),
    Knowledge("Ciencia", "Antibióticos y resistencia", "Los antibióticos actúan contra bacterias, no contra virus como los que causan resfriados o gripe. Usarlos sin indicación, de forma incorrecta o compartirlos favorece efectos adversos y resistencia antimicrobiana. La elección y duración corresponden a un profesional sanitario.", listOf("antibiotico", "bacteria", "virus", "resistencia")),
    Knowledge("Ciencia", "Correlación no implica causalidad", "Dos variables pueden cambiar juntas sin que una cause la otra. La asociación puede deberse a azar, causalidad inversa o una tercera variable. Para evaluar causalidad se consideran mecanismos plausibles, temporalidad, controles, replicación y diseños adecuados.", listOf("correlacion", "causalidad", "variables", "experimento")),
    Knowledge("Matemáticas", "Probabilidad complementaria", "La probabilidad de que un evento no ocurra es uno menos la probabilidad de que ocurra: P(no A) = 1 - P(A). Es útil para calcular al menos un éxito usando el complemento de ningún éxito, cuando se cumplen las condiciones del modelo.", listOf("probabilidad", "complemento", "evento", "azar")),
    Knowledge("Matemáticas", "Probabilidad de eventos independientes", "Si dos eventos son independientes, la probabilidad de que ambos ocurran es el producto de sus probabilidades: P(A y B) = P(A) × P(B). La independencia debe justificarse; no se debe asumir solo porque los eventos sean distintos.", listOf("probabilidad", "independiente", "producto", "eventos")),
    Knowledge("Matemáticas", "Regla de tres y proporcionalidad", "En una proporción directa, si una cantidad se multiplica por un factor, la otra también. Para a/b = c/x, despeja x = (b × c)/a, siempre que a no sea cero. Antes de calcular, verifica que la relación realmente sea proporcional.", listOf("regla de tres", "proporcion", "directa", "despejar")),
    Knowledge("Matemáticas", "Desviación estándar", "La desviación estándar resume cuánto se dispersan los datos respecto a su media. Una desviación pequeña indica valores más agrupados; una grande indica mayor dispersión. Es sensible a valores extremos y debe interpretarse junto con unidades, distribución y tamaño de muestra.", listOf("desviacion estandar", "dispersion", "media", "estadistica")),
    Knowledge("Tecnología", "CPU y GPU", "La CPU está diseñada para ejecutar tareas generales y variadas con baja latencia; la GPU contiene muchos núcleos orientados a operaciones paralelas. No toda tarea se acelera con una GPU: depende de que el trabajo pueda paralelizarse y de memoria y software disponibles.", listOf("cpu", "gpu", "procesador", "paralelo")),
    Knowledge("Tecnología", "Memoria RAM y almacenamiento", "La RAM guarda temporalmente datos de programas en uso y pierde su contenido al apagar el equipo. El almacenamiento SSD o disco conserva archivos sin energía. Más RAM ayuda con varias tareas simultáneas, mientras que un SSD suele mejorar arranque y carga.", listOf("ram", "memoria", "ssd", "disco", "almacenamiento")),
    Knowledge("Tecnología", "Cifrado simétrico y asimétrico", "El cifrado simétrico usa la misma clave para cifrar y descifrar y suele ser eficiente. El asimétrico usa un par de claves relacionadas, pública y privada, y facilita intercambio de claves y firmas digitales. Los sistemas reales suelen combinar ambos.", listOf("cifrado", "simetrico", "asimetrico", "clave publica", "privada")),
    Knowledge("Tecnología", "Copias de seguridad 3-2-1", "La regla 3-2-1 recomienda conservar tres copias de los datos, en dos tipos de soporte y una fuera de la ubicación principal. Comprueba periódicamente que las copias se puedan restaurar; una copia no probada puede fallar cuando más se necesita.", listOf("backup", "respaldo", "3-2-1", "restaurar")),
    Knowledge("Mundo DJ", "Compresión de audio", "La compresión reduce el rango dinámico al controlar cuánto se atenúan las señales que superan un umbral. Ratio, ataque, liberación y knee determinan su comportamiento. Una compresión excesiva puede quitar transitorios y hacer que la mezcla pierda impacto.", listOf("compresor", "compresion", "ratio", "ataque", "release")),
    Knowledge("Mundo DJ", "Limitador y clipping", "Un limitador controla picos por encima de un techo configurado, pero no corrige una mezcla saturada en etapas anteriores. El clipping ocurre cuando una señal supera el margen disponible y puede generar distorsión. Ajusta ganancias antes de elevar el volumen final.", listOf("limitador", "clipping", "saturacion", "techo", "headroom")),
    Knowledge("Mundo DJ", "Reverberación y delay", "La reverberación simula reflexiones densas de un espacio y aporta sensación de ambiente. El delay repite la señal en intervalos definidos. Ajusta tiempo, feedback y mezcla húmeda para que los efectos no oculten voces, golpes ni el ritmo principal.", listOf("reverb", "reverberacion", "delay", "eco", "efectos")),
    Knowledge("Mundo DJ", "Ganancia frente a volumen", "La ganancia controla el nivel de señal en una etapa de la cadena; el volumen suele referirse al nivel de salida o escucha. Subir ganancia puede provocar saturación antes del control de volumen. Ajusta cada etapa observando medidores y escuchando distorsión.", listOf("ganancia", "volumen", "nivel", "señal", "audio")),
    Knowledge("Sexualidad y salud sexual", "Ventana de detección de ITS", "Cada infección tiene pruebas y periodos ventana diferentes. Un resultado negativo demasiado pronto puede no descartar una exposición reciente. Consulta un servicio de salud para elegir la prueba y el momento adecuados; si hay síntomas o exposición de riesgo, no esperes a que aparezcan señales.", listOf("its", "prueba", "ventana", "deteccion", "exposicion")),
    Knowledge("Sexualidad y salud sexual", "Anticoncepción de emergencia", "La anticoncepción de emergencia puede reducir la posibilidad de embarazo después de una relación sin protección o falla del método. Las opciones tienen plazos y disponibilidad distintos y funcionan mejor cuanto antes se usan. No interrumpe un embarazo ya establecido ni protege contra ITS; solicita orientación sanitaria o farmacéutica cuanto antes.", listOf("anticoncepcion emergencia", "pastilla dia siguiente", "embarazo", "plazo")),
    Knowledge("Sexualidad y salud sexual", "Lubricación y comodidad", "La lubricación puede variar por excitación, hormonas, medicamentos, estrés y otras condiciones. Un lubricante compatible puede reducir fricción; con preservativos de látex se suelen recomendar opciones a base de agua o silicona y evitar aceites. El dolor persistente merece valoración sanitaria.", listOf("lubricante", "lubricacion", "friccion", "preservativo", "dolor")),
    Knowledge("Pensamiento crítico", "Cómo evaluar una fuente", "Revisa quién publica, qué evidencia presenta, cuándo se actualizó, qué método usó y si otras fuentes independientes coinciden. Distingue datos, interpretación y opinión. Una afirmación llamativa sin método verificable no se vuelve fiable por repetirse muchas veces.", listOf("fuentes", "evidencia", "verificar", "fiabilidad", "investigacion")),
    Knowledge("Pensamiento crítico", "Razonamiento por hipótesis", "Define el problema y formula varias explicaciones posibles. Para cada hipótesis identifica qué observación la apoyaría o debilitaría, prueba primero alternativas seguras y cambia una variable a la vez. Actualiza la conclusión cuando aparezcan datos nuevos.", listOf("hipotesis", "razonamiento", "diagnostico", "prueba", "evidencia")),
    Knowledge("Finanzas personales", "Interés nominal y efectivo", "La tasa nominal anual no refleja por sí sola el efecto de capitalizar intereses durante el año. La tasa efectiva incorpora la frecuencia de capitalización: una tasa nominal dividida en periodos puede producir una tasa efectiva mayor. Compara tasas equivalentes y comisiones.", listOf("tasa nominal", "tasa efectiva", "capitalizacion", "interes")),
    Knowledge("Finanzas personales", "Inflación y poder adquisitivo", "La inflación es el aumento generalizado y sostenido de precios. Si los ingresos crecen menos que los precios, el poder adquisitivo disminuye. La inflación promedio no significa que todos los productos suban igual ni que cada hogar tenga la misma experiencia.", listOf("inflacion", "precios", "poder adquisitivo", "economia")),
    Knowledge("Historia", "Causa y consecuencia histórica", "Los acontecimientos históricos suelen tener causas múltiples: condiciones de largo plazo, tensiones acumuladas y detonantes inmediatos. Para explicarlos compara fuentes, distingue hechos de interpretaciones y considera quiénes se beneficiaron, quiénes perdieron y qué cambió con el tiempo.", listOf("historia", "causas", "consecuencias", "contexto", "fuentes")),
    Knowledge("Idiomas", "Aprender vocabulario con recuperación activa", "Para recordar vocabulario, intenta recuperar la palabra antes de mirar la respuesta y repásala en intervalos crecientes. Usa la palabra en una frase propia y escucha ejemplos naturales. La práctica distribuida suele ser más duradera que releer muchas veces en una sola sesión.", listOf("idiomas", "vocabulario", "memoria", "repeticion espaciada"))
)

private fun knowledgeArrayToJson(entries: List<Knowledge>): JSONArray = JSONArray().apply {
    entries.forEach { entry ->
        put(JSONObject().put("area", entry.area).put("title", entry.title).put("body", entry.body)
            .put("keywords", JSONArray(entry.keywords)))
    }
}

private fun parseKnowledgePack(raw: String): List<Knowledge> {
    require(raw.length <= 5_000_000) { "El paquete supera el límite de 5 MB" }
    val root = JSONObject(raw)
    require(root.optInt("formatVersion", 0) == 1) { "Versión de paquete no compatible" }
    val array = root.getJSONArray("items")
    require(array.length() in 1..5000) { "El paquete debe contener entre 1 y 5000 fichas" }
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        val area = item.getString("area").trim()
        val title = item.getString("title").trim()
        val body = item.getString("body").trim()
        require(area.isNotBlank() && title.isNotBlank() && body.isNotBlank()) { "Hay una ficha incompleta" }
        val keywordsJson = item.optJSONArray("keywords") ?: JSONArray()
        val keywords = List(keywordsJson.length()) { keywordsJson.getString(it).take(80) }
        Knowledge(area.take(80), title.take(160), body.take(12000), keywords)
    }
}

private fun normalize(value: String): String = value.lowercase()
    .replace("á", "a").replace("é", "e").replace("í", "i")
    .replace("ó", "o").replace("ú", "u").replace("ñ", "n")

internal data class KnowledgeMatch(val entry: Knowledge, val score: Double, val coverage: Double)

private fun findRelevantKnowledgeMatches(question: String, entries: List<Knowledge>, limit: Int = 3): List<KnowledgeMatch> {
    val stopWords = setOf("que", "como", "cuando", "donde", "quien", "cual", "cuales", "por", "para", "con", "una", "uno", "unos", "unas", "los", "las", "del", "al", "de", "la", "el", "en", "es", "son", "ser", "me", "mi", "mis", "te", "tu", "tus", "yo", "hay", "sobre", "acerca", "dime", "explica", "quiero", "saber", "puedes", "podrias", "favor", "porfa", "porfavor")
    fun tokens(value: String): Set<String> = LocalQueryLanguage.tokens(value, stopWords)
    // Small, transparent synonym map: expansions help users who use a different
    // everyday term, while original query matches keep the strongest weight.
    val synonyms = mapOf(
        "cancion" to setOf("pista", "tema"), "pista" to setOf("cancion", "tema"),
        "tema" to setOf("cancion", "pista"), "mezclar" to setOf("mezcla", "mix"),
        "mezcla" to setOf("mezclar", "mix"), "condon" to setOf("preservativo"),
        "preservativo" to setOf("condon"), "its" to setOf("infeccion", "transmision"),
        "bpm" to setOf("tempo", "beats"), "tempo" to setOf("bpm", "velocidad"),
        "audifonos" to setOf("auriculares"), "auriculares" to setOf("audifonos"),
        "computadora" to setOf("ordenador", "pc"), "ordenador" to setOf("computadora", "pc"),
        "celular" to setOf("telefono", "movil"), "telefono" to setOf("celular", "movil"),
        "respaldo" to setOf("backup", "copia"), "backup" to setOf("respaldo", "copia"),
        "ahorrar" to setOf("ahorro"), "ahorro" to setOf("ahorrar"),
        "contrasena" to setOf("clave"), "clave" to setOf("contrasena"),
        "microfono" to setOf("micro"), "micro" to setOf("microfono"),
        "bocina" to setOf("altavoz", "parlante"), "altavoz" to setOf("bocina", "parlante"),
        "parlante" to setOf("bocina", "altavoz"), "mezcladora" to setOf("mixer", "controlador"),
        "mixer" to setOf("mezcladora"), "audicion" to setOf("oido", "escucha"),
        "oido" to setOf("audicion", "escucha"), "laptop" to setOf("portatil", "computadora"),
        "portatil" to setOf("laptop", "computadora"), "wifi" to setOf("inalambrico", "red"),
        "inalambrico" to setOf("wifi", "wireless"), "internet" to setOf("red", "web"),
        "web" to setOf("internet", "sitio"), "embarazo" to setOf("gestacion"),
        "gestacion" to setOf("embarazo"), "menstruacion" to setOf("regla", "periodo"),
        "regla" to setOf("menstruacion", "periodo"), "periodo" to setOf("menstruacion", "regla"),
        "vih" to setOf("sida"), "sida" to setOf("vih"),
        "presion" to setOf("tension"), "tension" to setOf("presion"),
        "temperatura" to setOf("calor", "frio"), "calor" to setOf("temperatura"),
        "velocidad" to setOf("rapidez"), "rapidez" to setOf("velocidad"),
        "promedio" to setOf("media"), "media" to setOf("promedio"),
        "porcentaje" to setOf("tanto por ciento"), "dinero" to setOf("finanzas", "efectivo"),
        "finanzas" to setOf("dinero", "economia"), "economia" to setOf("finanzas"),
        "copia" to setOf("respaldo", "backup"), "restaurar" to setOf("recuperar"),
        "recuperar" to setOf("restaurar")
    )
    val query = normalize(question)
    val queryTokens = tokens(question)
    if (queryTokens.isEmpty() || entries.isEmpty()) return emptyList()
    val expandedTokens = LocalConceptGraph.expandTokens(
        queryTokens.flatMap { token -> setOf(token) + synonyms[token].orEmpty() }.toSet()
    )
    val documentTokens = entries.map { tokens(it.title + " " + it.body + " " + it.keywords.joinToString(" ")) }
    val documentFrequency = expandedTokens.associateWith { token -> documentTokens.count { token in it } }
    fun idf(token: String): Double {
        val df = documentFrequency[token] ?: 0
        return kotlin.math.ln(1.0 + (entries.size - df + 0.5) / (df + 0.5))
    }
    val ranked = entries.map { entry ->
        val title = normalize(entry.title)
        val titleTokens = tokens(entry.title)
        val keywordTexts = entry.keywords.map(::normalize)
        val keywordTokens = tokens(entry.keywords.joinToString(" "))
        val bodyTokens = tokens(entry.body)
        val allEntryTokens = titleTokens + keywordTokens + bodyTokens
        val matched = queryTokens.count { it in allEntryTokens }
        val originalTitleScore = queryTokens.filter { it in titleTokens }.sumOf { idf(it) * 4.0 }
        val originalKeywordScore = queryTokens.filter { it in keywordTokens }.sumOf { idf(it) * 4.5 }
        val originalBodyScore = queryTokens.filter { it in bodyTokens }.sumOf { idf(it) * 0.65 }
        val expandedOnly = expandedTokens - queryTokens
        val synonymTitleScore = expandedOnly.filter { it in titleTokens }.sumOf { idf(it) * 1.1 }
        val synonymKeywordScore = expandedOnly.filter { it in keywordTokens }.sumOf { idf(it) * 1.25 }
        val synonymBodyScore = expandedOnly.filter { it in bodyTokens }.sumOf { idf(it) * 0.18 }
        val exactTitle = query.contains(title) || (title.isNotBlank() && title in query)
        val exactKeyword = keywordTexts.any { it.length >= 4 && query.contains(it) }
        val phraseBonus = (if (exactTitle) 9.0 else 0.0) + (if (exactKeyword) 6.0 else 0.0)
        val coverage = matched.toDouble() / queryTokens.size
        val score = originalTitleScore + originalKeywordScore + originalBodyScore +
            synonymTitleScore + synonymKeywordScore + synonymBodyScore + phraseBonus
        KnowledgeMatch(entry, score * (0.55 + 0.45 * coverage), coverage)
    }.sortedByDescending { it.score }
    val best = ranked.firstOrNull() ?: return emptyList()
    val secondScore = ranked.getOrNull(1)?.score ?: 0.0
    // Do not confidently answer a long, multi-part query from a tiny token overlap.
    val hasNegation = queryTokens.any { it in setOf("no", "nunca", "jamas", "tampoco", "sin") }
    val bestTokens = tokens(best.entry.title + " " + best.entry.keywords.joinToString(" ") + " " + best.entry.body)
    val negationSupported = !hasNegation || queryTokens.any { it in bestTokens && it in setOf("no", "nunca", "jamas", "tampoco", "sin") }
    val hasFocusedMatch = queryTokens.any { it in tokens(best.entry.title + " " + best.entry.keywords.joinToString(" ")) }
    val confidentPhrase = query.contains(normalize(best.entry.title)) || best.entry.keywords.any { it.length >= 4 && query.contains(normalize(it)) }
    val evidenceDecision = RetrievalEvidencePolicy.evaluate(
        score = best.score,
        coverage = best.coverage,
        queryTokenCount = queryTokens.size,
        secondScore = secondScore,
        hasFocusedMatch = hasFocusedMatch,
        negationSupported = negationSupported,
        confidentPhrase = confidentPhrase
    )
    if (evidenceDecision != EvidenceDecision.ACCEPT) return emptyList()
    return ranked.filterIndexed { index, item ->
        index == 0 || (item.score >= best.score * 0.52 && item.coverage >= 0.25)
    }.take(limit)
}

private fun composeKnowledgeAnswer(matches: List<KnowledgeMatch>): String? {
    val primaryMatch = matches.firstOrNull() ?: return null
    val primary = primaryMatch.entry
    val primaryText = primary.title + " " + primary.keywords.joinToString(" ") + " " + primary.body

    // Only add a second explanation when the local concept graph finds a real
    // shared topic, not merely a coincidental common word.
    val related = matches.drop(1)
        .filter { candidate ->
            val candidateText = candidate.entry.title + " " +
                candidate.entry.keywords.joinToString(" ") + " " + candidate.entry.body
            candidate.score >= primaryMatch.score * 0.62 &&
                LocalConceptGraph.sharedConceptCount(primaryText, candidateText) >= 2
        }
        .map { it.entry }
        .distinctBy { it.title }
        .take(2)

    return buildString {
        append("Sobre " + primary.title + ": " + primary.body)
        if (related.isNotEmpty()) {
            append("\n\nConceptos relacionados:")
            related.forEach { append("\n• " + it.title + ": " + it.body) }
        }
    }
}

/**
 * Adds the previous user topic to short follow-up questions.
 * This keeps retrieval contextual without loading a language model or using the network.
 */
private fun contextualizeQuestion(question: String, previousMessages: List<String>): String =
    ConversationContextEngine.contextualize(question, previousMessages)

/** Answers basic arithmetic locally, without starting LiteRT inference. */
/** Small deterministic expression parser: precedence, parentheses, powers and percentages. */
private fun quickMathAnswer(question: String): String? {
    var expression = normalize(question).trim()
        .replace(Regex("^(cuanto es|cuanto da|calcula|resuelve|resultado de|cuanto seria)\\s+"), "")
        .replace(Regex("\\s+(multiplicado por|por)\\s+"), " * ")
        .replace(Regex("\\s+(dividido entre|dividido por|entre)\\s+"), " / ")
        .replace(Regex("\\s+(mas)\\s+"), " + ")
        .replace(Regex("\\s+(menos)\\s+"), " - ")
        .replace(Regex("\\s+de\\s+"), " * ")
        .replace(Regex("(?<=\\d)x(?=\\d)"), "*")
        .replace("×", "*").replace("÷", "/")
        .replace(',', '.')
    val firstDigit = expression.indexOfFirst { it.isDigit() }
    if (firstDigit < 0) return null
    expression = expression.substring(firstDigit)
        .takeWhile { it.isDigit() || it in ".+-*/^()% " }
        .trim()
    if (expression.isBlank() || !expression.any { it in "+-*/^%" || it == '(' }) return null
    return try {
        val result = LocalMathParser(expression).parse().stripTrailingZeros().toPlainString()
        "$expression = $result."
    } catch (_: Exception) {
        null
    }
}

/** Answers broad capability questions from the knowledge actually installed on this device. */
private fun quickCapabilityAnswer(question: String, entries: List<Knowledge>): String? {
    val q = normalize(question).trim()
    val asksCapability = listOf(
        "que tanto sabes", "cuanto sabes", "que sabes de", "que sabes sobre",
        "que puedes hacer en", "que conocimientos tienes de"
    ).any(q::contains)
    if (!asksCapability) return null

    val topic = when {
        q.contains("matematic") -> "matemáticas"
        q.contains("historia") -> "historia"
        q.contains("ciencia") || q.contains("fisica") || q.contains("quimica") -> "ciencia"
        q.contains("tecnolog") || q.contains("programacion") -> "tecnología"
        q.contains("dj") || q.contains("musica") -> "Mundo DJ"
        q.contains("salud") || q.contains("sexual") -> "salud"
        else -> q.substringAfterLast(" de ").substringAfterLast(" sobre ").trim()
            .ifBlank { "ese tema" }
    }
    val matches = entries.filter { entry ->
        val haystack = normalize(entry.area + " " + entry.title + " " + entry.keywords.joinToString(" "))
        when (topic) {
            "matemáticas" -> haystack.contains("matematic") || haystack.contains("probabilidad") || haystack.contains("estadistica")
            "historia" -> haystack.contains("historia")
            "ciencia" -> haystack.contains("ciencia") || haystack.contains("fisica") || haystack.contains("quimica")
            "tecnología" -> haystack.contains("tecnologia") || haystack.contains("programacion")
            "Mundo DJ" -> haystack.contains("dj") || haystack.contains("mezcla") || haystack.contains("bpm")
            "salud" -> haystack.contains("salud") || haystack.contains("sexual")
            else -> haystack.contains(normalize(topic))
        }
    }.distinctBy { it.title }.take(6)

    if (matches.isEmpty()) {
        return "Puedo intentar ayudarte con $topic, pero todavía tengo poca información local sobre ese tema. ¿Qué necesitas saber?"
    }
    val subjects = matches.joinToString(", ") { it.title }
    return "Tengo información sobre $topic, por ejemplo: $subjects. Puedo explicarte esos temas y resolver ejercicios con los datos necesarios. ¿Qué quieres probar primero?"
}

private fun quickGreeting(question: String, name: String): String? {
    val q = normalize(question).trim().replace(Regex("[¿?¡!,.;]+"), " ").replace(Regex("\\s+"), " ")
    val greetings = setOf("hola", "holaa", "buenos dias", "buen dia", "buenas tardes", "buenas noches", "que tal", "como estas", "como esta", "que onda", "hey", "hello", "hi")
    return when {
        q in greetings -> when (q) {
            "buenos dias", "buen dia" -> "¡Muy buenos días! 😊 ¿Cómo amaneciste? Estoy aquí para ayudarte."
            "buenas tardes" -> "¡Muy buenas tardes! 😊 ¿Qué hacemos hoy?"
            "buenas noches" -> "¡Muy buenas noches! 😊 ¿En qué puedo ayudarte?"
            "como estas", "como esta" -> "¡Muy bien y listo para conversar! 😊 ¿Cómo estás tú?"
            "que tal", "que onda", "hey", "hello", "hi" -> "¡Hola! 😊 Qué gusto leerte. ¿Qué te gustaría hacer hoy?"
            else -> "¡Hola! 😊 Soy $name. Estoy aquí para ayudarte. ¿Qué te gustaría platicar?"
        }
        else -> null
    }
}

private fun buildConversationContext(lines: List<String>): String =
    lines.takeLast(10).joinToString("\n") { line ->
        val speaker = if (line.startsWith("Tú:")) "Usuario" else "NEXA"
        "$speaker: ${line.substringAfter(":").trim().take(700)}"
    }.takeLast(6000)

@Composable
fun NexaApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val prefs = remember { context.getSharedPreferences("nexa_profile", Context.MODE_PRIVATE) }
    var customKnowledge by remember {
        mutableStateOf(runCatching {
            parseKnowledgePack(prefs.getString("knowledgePack", "") ?: "")
        }.getOrDefault(emptyList()))
    }
    var knowledgeStatus by remember { mutableStateOf("Biblioteca local: ${starterKnowledge.size + expertKnowledgeV73.size + expertKnowledgeV74.size + expertKnowledgeV77.size + expertKnowledgeV78.size + expertKnowledgeV80.size + expertKnowledgeV81.size + expertKnowledgeV85.size + expertKnowledgeV86.size + expertKnowledgeV121.size + medicalKnowledgeV122.size + medicalKnowledgeV123.size + medicalKnowledgeV124.size + customKnowledge.size + LocalLearningStore(prefs).readKnowledge().size} fichas" + if (NitroManualKnowledge.isImported(context)) " · Manual Dodge Nitro integrado" else "") }
    val allKnowledge = remember(customKnowledge, prefs.getString("nexa_verified_learning_v1", "[]")) { starterKnowledge + expertKnowledgeV73 + expertKnowledgeV74 + expertKnowledgeV77 + expertKnowledgeV78 + expertKnowledgeV80 + expertKnowledgeV81 + expertKnowledgeV85 + expertKnowledgeV86 + expertKnowledgeV121 + medicalKnowledgeV122 + medicalKnowledgeV123 + medicalKnowledgeV124 + customKnowledge + LocalLearningStore(prefs).readKnowledge() }
    val knowledgePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val displayName = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else ""
                }.orEmpty()
            }.getOrDefault("")
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            val isZip = displayName.endsWith(".zip", ignoreCase = true) ||
                mimeType.contains("zip", ignoreCase = true)
            if (isZip) {
                knowledgeStatus = "Integrando el manual en el cerebro local…"
                coroutineScope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            NitroManualKnowledge.import(context, uri) { current, total ->
                                Handler(Looper.getMainLooper()).post {
                                    knowledgeStatus = "Integrando manual en el cerebro local: $current de $total páginas…"
                                }
                            }
                        }
                    }.onSuccess { count ->
                        knowledgeStatus = "Cerebro local ampliado: $count páginas del manual Dodge Nitro integradas. NEXA las buscará automáticamente al responder preguntas relacionadas."
                    }.onFailure { error ->
                        knowledgeStatus = "No se pudo integrar el manual: ${error.message ?: "archivo ZIP no válido"}"
                    }
                }
            } else {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("No se pudo abrir el archivo")
                    val incoming = parseKnowledgePack(raw)
                    val merged = (customKnowledge + incoming)
                        .distinctBy { normalize(it.area + "|" + it.title) }
                        .take(5000)
                    customKnowledge = merged
                    val savedPack = JSONObject()
                        .put("formatVersion", 1)
                        .put("items", knowledgeArrayToJson(merged))
                    prefs.edit().putString("knowledgePack", savedPack.toString()).apply()
                    knowledgeStatus = "Biblioteca ampliada: ${starterKnowledge.size + expertKnowledgeV73.size + expertKnowledgeV74.size + expertKnowledgeV77.size + expertKnowledgeV78.size + expertKnowledgeV80.size + expertKnowledgeV81.size + expertKnowledgeV85.size + expertKnowledgeV86.size + expertKnowledgeV121.size + medicalKnowledgeV122.size + medicalKnowledgeV123.size + medicalKnowledgeV124.size + merged.size + LocalLearningStore(prefs).readKnowledge().size} fichas locales."
                }.onFailure {
                    knowledgeStatus = "No se pudo importar el paquete: ${it.message ?: "formato inválido"}"
                }
            }
        }
    }
    var assistantName by remember { mutableStateOf(prefs.getString("assistantName", "NEXA")?.ifBlank { "NEXA" } ?: "NEXA") }
    var assistantNickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var setupAssistantName by remember { mutableStateOf(assistantName) }
    var setupNickname by remember { mutableStateOf(assistantNickname) }
    var selectedGender by remember { mutableStateOf(prefs.getString("gender", null) ?: "Mujer") }
    var showGenderSetup by remember { mutableStateOf(!prefs.getBoolean("profileSetupComplete", false)) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var immersiveMenuExpanded by remember { mutableStateOf(false) }
    var showCasaSettings by remember { mutableStateOf(false) }
    var casaUrl by remember { mutableStateOf(CasaHomeAssistantSettings.load(context)?.baseUrl.orEmpty()) }
    var casaToken by remember { mutableStateOf(CasaHomeAssistantSettings.load(context)?.token.orEmpty()) }
    var casaStatus by remember { mutableStateOf(if (CasaHomeAssistantSettings.load(context) != null) "Home Assistant configurado. Pulsa Buscar en la red para detectar tus dispositivos." else "Control local de casa sin configurar.") }
    var casaEntities by remember { mutableStateOf<List<String>>(emptyList()) }
    var casaWorking by remember { mutableStateOf(false) }
    var bridgeUrl by remember { mutableStateOf(CasaBridgeSettings.load(context)?.baseUrl.orEmpty()) }
    var bridgeToken by remember { mutableStateOf(CasaBridgeSettings.load(context)?.token.orEmpty()) }
    var bridgeStatus by remember { mutableStateOf(if (CasaBridgeSettings.load(context) != null) "Puente Windows configurado." else "Puente Windows sin conectar.") }
    var bridgeDevices by remember { mutableStateOf<List<CasaBridgeDevice>>(emptyList()) }
    var bridgeWorking by remember { mutableStateOf(false) }
    // Open directly in the immersive avatar view; the user can reveal chat with “Mostrar conversación”.
    var showConversationPanel by remember { mutableStateOf(false) }
    val assistantDisplayName = assistantNickname.trim().ifBlank { assistantName.trim().ifBlank { "NEXA" } }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice", false)) }
    var responseMode by remember { mutableStateOf(prefs.getString("responseMode", "BOTH") ?: "BOTH") }
    var personalityMode by remember { mutableStateOf(prefs.getString("personalityMode", "EDUCADO") ?: "EDUCADO") }
    var personalityModeDraft by remember { mutableStateOf(personalityMode) }
    var customPersonality by remember { mutableStateOf(prefs.getString("customPersonality", "") ?: "") }
    var customPersonalityDraft by remember { mutableStateOf(customPersonality) }
    var showPersonalityDialog by remember { mutableStateOf(false) }
    var showUserMessages by remember { mutableStateOf(prefs.getBoolean("showUserMessages", true)) }
    var wakeListening by remember { mutableStateOf(prefs.getBoolean("wakeListening", false)) }
    var wakeStatus by remember { mutableStateOf(if (wakeListening) "Comprobando escucha…" else "Escucha apagada") }
    DisposableEffect(context) {
        val statusReceiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action != WakeWordService.ACTION_STATUS) return
                val active = intent.getBooleanExtra(WakeWordService.EXTRA_ACTIVE, false)
                val message = intent.getStringExtra(WakeWordService.EXTRA_MESSAGE).orEmpty()
                wakeListening = active
                wakeStatus = message.ifBlank { if (active) "Escucha activa" else "Escucha apagada" }
                prefs.edit().putBoolean("wakeListening", active).apply()
            }
        }
        ContextCompat.registerReceiver(
            context, statusReceiver, IntentFilter(WakeWordService.ACTION_STATUS),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(statusReceiver) } }
    }
    val startWakeService = {
        wakeListening = false
        wakeStatus = "Iniciando escucha…"
        prefs.edit().putBoolean("wakeListening", false).apply()
        runCatching {
            ContextCompat.startForegroundService(context, Intent(context, WakeWordService::class.java))
        }.onFailure {
            wakeListening = false
            wakeStatus = "No se pudo iniciar: ${it.message ?: "revisa permisos"}"
            prefs.edit().putBoolean("wakeListening", false).apply()
        }
    }
    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startWakeService()
        else wakeStatus = "Permiso de micrófono denegado."
    }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startWakeService()
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    var speechReady by remember { mutableStateOf(false) }
    var avatarSpeaking by remember { mutableStateOf(false) }
    var avatarMouthOpen by remember { mutableFloatStateOf(0f) }
    var avatarMouthViseme by remember { mutableStateOf(AvatarViseme.REST) }
    var avatarSpeechText by remember { mutableStateOf("") }
    val speech = remember(context) {
        TextToSpeech(context) { status -> speechReady = status == TextToSpeech.SUCCESS }
    }
    LaunchedEffect(speechReady, selectedGender) {
        if (speechReady) {
            val availableSpanish = runCatching { speech.availableLanguages.orEmpty() }.getOrDefault(emptySet())
            val preferredLocale = SpeechLanguagePolicy.selectSpanish(availableSpanish) ?: Locale("es", "MX")
            val languageStatus = speech.setLanguage(preferredLocale)
            if (languageStatus == TextToSpeech.LANG_MISSING_DATA ||
                languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
                speech.setLanguage(Locale("es"))
            }
            val wanted = if (selectedGender == "Hombre") "male" else "female"
            val matching = speech.voices?.firstOrNull { voice ->
                voice.locale.language == "es" &&
                    voice.name.contains(wanted, ignoreCase = true)
            }
            if (matching != null) speech.voice = matching
        }
    }
    DisposableEffect(speech) {
        val visemeHandler = Handler(Looper.getMainLooper())
        var sequenceGeneration = 0
        speech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Handler(Looper.getMainLooper()).post { avatarSpeaking = true; avatarMouthOpen = 0f; avatarMouthViseme = AvatarViseme.REST }
            }
            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                val safeStart = start.coerceIn(0, avatarSpeechText.length)
                val safeEnd = end.coerceIn(0, avatarSpeechText.length)
                val spokenRange = if (safeEnd >= safeStart) avatarSpeechText.substring(safeStart, safeEnd) else ""
                val sequence = AvatarLipSyncPolicy.visemeSequenceForTextRange(spokenRange)
                val generation = ++sequenceGeneration
                Handler(Looper.getMainLooper()).post { avatarMouthOpen = maxOf(avatarMouthOpen, 0.38f) }
                sequence.forEachIndexed { index, viseme ->
                    visemeHandler.postDelayed({
                        if (generation == sequenceGeneration && avatarSpeaking) avatarMouthViseme = viseme
                    }, index * 72L)
                }
            }
            override fun onAudioAvailable(utteranceId: String?, audio: ByteArray?) {
                val level = AvatarLipSyncPolicy.audioAmplitude(audio ?: return)
                Handler(Looper.getMainLooper()).post { avatarMouthOpen = AvatarLipSyncPolicy.smoothAmplitude(avatarMouthOpen, level) }
            }
            override fun onDone(utteranceId: String?) {
                sequenceGeneration++
                visemeHandler.removeCallbacksAndMessages(null)
                Handler(Looper.getMainLooper()).post { avatarSpeaking = false; avatarMouthOpen = 0f; avatarMouthViseme = AvatarViseme.REST }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                sequenceGeneration++
                visemeHandler.removeCallbacksAndMessages(null)
                Handler(Looper.getMainLooper()).post { avatarSpeaking = false; avatarMouthOpen = 0f; avatarMouthViseme = AvatarViseme.REST }
            }
        })
        onDispose { sequenceGeneration++; visemeHandler.removeCallbacksAndMessages(null); speech.stop(); speech.shutdown() }
    }

    val localAi = remember(context) { LocalAiManager.shared(context).also { it.retain() } }
    var aiReady by remember { mutableStateOf(false) }
    var brainWorking by remember { mutableStateOf(true) }
    var aiStatus by remember { mutableStateOf("Preparando tu asistente…") }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var liveResponse by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(runCatching {
            val array = JSONArray(prefs.getString("messages", "[]"))
            List(array.length()) { array.getString(it) }
        }.getOrDefault(emptyList()).ifEmpty {
            listOf("$assistantDisplayName: ¡Hola! Soy tu asistente. Pregúntame lo que quieras; no necesitas elegir ningún tema.")
        })
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val latestQuestion = messages.lastOrNull { it.startsWith("Tú:") }?.substringAfter("Tú:") ?: ""
    val avatarRole = remember(latestQuestion) { AvatarPersonaRouter.resolve(latestQuestion) }
    val avatarFace = AvatarPersonaRouter.displayFor(avatarRole, selectedGender)
    val avatarMotionState = when {
        avatarSpeaking -> AvatarMotionState.SPEAKING
        busy -> AvatarMotionState.THINKING
        wakeListening -> AvatarMotionState.LISTENING
        else -> AvatarMotionState.IDLE
    }
    val avatarVisual = remember(avatarRole, selectedGender, avatarMotionState) {
        AvatarVisualContract.create(
            persona = avatarRole,
            genderPreference = selectedGender,
            motionState = avatarMotionState
        )
    }

    DisposableEffect(localAi) { onDispose { localAi.release() } }

    val startBrainSetup: () -> Unit = {
        brainWorking = true
        aiStatus = "Cargando el cerebro conversacional en este teléfono…"
        localAi.initialize(
            ready = {
                aiReady = true
                brainWorking = false
                aiStatus = "Cerebro conversacional local listo. Tus preguntas se procesan en el teléfono."
            },
            failed = { error ->
                aiReady = false
                brainWorking = false
                aiStatus = error
            }
        )
    }
    val installBrain: () -> Unit = {
        brainWorking = true
        downloadProgress = 0
        aiStatus = "Descargando el modelo conversacional (aprox. 647 MB)…"
        localAi.download(
            progress = { downloadProgress = it },
            complete = {
                aiStatus = "Modelo descargado y verificado. Preparando NEXA…"
                startBrainSetup()
            },
            failed = {
                brainWorking = false
                aiStatus = it
            }
        )
    }

    LaunchedEffect(localAi) {
        if (localAi.hasModel()) startBrainSetup()
        else {
            aiReady = false
            brainWorking = false
            aiStatus = "Para conversar libremente sin internet, instala el modelo local una sola vez."
        }
    }

    LaunchedEffect(messages) {
        val array = JSONArray()
        messages.takeLast(150).forEach { array.put(it) }
        prefs.edit().putString("messages", array.toString()).apply()
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    LaunchedEffect(liveResponse) {
        if (liveResponse.isNotBlank() && messages.isNotEmpty()) {
            // Keep the conversation anchored while tokens arrive.
            val lastIndex = messages.lastIndex
            if (lastIndex >= 0) listState.scrollToItem(lastIndex)
        }
    }

    val sendMessage: () -> Unit = {
        val question = prompt.trim()
        if (question.isNotEmpty() && !busy) {
            coroutineScope.launch {
            busy = true
            // Sending returns the UI to the immersive avatar view.
            keyboardController?.hide()
            focusManager.clearFocus()
            showConversationPanel = false
            val resolvedPersonalityMode = ResponsePersonalityPolicy.resolve(personalityMode, question)
            val casaReply = try { CasaCommandRouter.reply(context, question) } catch (error: Exception) { "No pude comunicarme con los dispositivos de casa: ${error.localizedMessage ?: "error de red"}." }
            busy = false
            val deviceActionReply = casaReply ?: AndroidActionRouter.execute(context, question)
            val learningReply = LocalLearningStore(prefs).handleTeachingCommand(question)
            val memoryReply = LocalMemoryStore(prefs).handleCommand(question)
            val previousConversation = messages
            val contextualQuestion = contextualizeQuestion(question, previousConversation)
            val questionPlan = LocalQuestionPlanner.create(contextualQuestion)
            val detectedDomain = DomainContextRouter.classify(contextualQuestion)
            messages = messages + "Tú: $question"
            prompt = ""
            val mathReply = quickMathAnswer(question)
            val greetingReply = quickGreeting(question, assistantDisplayName)
            // Keep retrieval inside the detected subject. This prevents medical
            // fichas from leaking into automotive answers and vice versa.
            val knowledgeBase = allKnowledge.filter { entry ->
                DomainContextRouter.isCompatible(detectedDomain, entry.area)
            }
            val partMatches = questionPlan.subQuestions.mapIndexed { index, part ->
                if (index == 0) {
                    findRelevantKnowledgeMatches(contextualQuestion, knowledgeBase, limit = 3)
                } else {
                    findRelevantKnowledgeMatches("${questionPlan.subQuestions.first()} $part", knowledgeBase, limit = 2)
                }
            }
            // The vehicle manual is searched inside the same general brain pipeline,
            // not through a separate specialty or user-selected response mode.
            val nitroMatches = withContext(Dispatchers.IO) {
                NitroManualKnowledge.search(context, contextualQuestion, limit = 4)
            }
            val integratedPartMatches = if (nitroMatches.isEmpty()) partMatches else
                partMatches.mapIndexed { index, matches ->
                    if (index == 0) (matches + nitroMatches).distinctBy { it.entry.title }
                        .sortedByDescending { it.score } else matches
                }
            val knowledgeMatches = integratedPartMatches.flatten()
                .distinctBy { it.entry.title }
                .sortedByDescending { it.score }
                .take(if (questionPlan.isMultiPart) 7 else 4)
            val knowledgeReply = LocalMultiPartAnswerComposer.compose(questionPlan, integratedPartMatches)
                ?: LocalCognitionEngine.compose(contextualQuestion, knowledgeMatches)
            val capabilityReply = quickCapabilityAnswer(question, allKnowledge)
            // Fast commands stay instant. When the local LLM is ready, retrieved knowledge
            // becomes grounded context for reasoning instead of a rigid template answer.
            val medicalSafetyReply = if (detectedDomain == DomainContextRouter.Domain.MEDICAL) MedicalSafetyTriage.reply(question) else null
            val manualTranslationUnavailable = if (nitroMatches.isNotEmpty()) {
                if (!aiReady) "Encontré la información correspondiente en el manual del Dodge Nitro dentro de mi cerebro local. Para traducirla y explicártela fielmente en español necesito que esté instalado y cargado el modelo conversacional local."
                else "Encontré información del manual local, pero no pude traducirla correctamente en este intento. Inténtalo de nuevo."
            } else null
            val instantReplyRaw = medicalSafetyReply ?: deviceActionReply ?: learningReply ?: memoryReply ?: mathReply ?: greetingReply ?: capabilityReply ?:
                manualTranslationUnavailable?.takeIf { !aiReady } ?: knowledgeReply.takeIf { !aiReady && nitroMatches.isEmpty() }
            val instantReply = instantReplyRaw?.let { ResponsePersonalityPolicy.apply(it, resolvedPersonalityMode) }
            if (instantReply != null) {
                messages = messages + "$assistantDisplayName: $instantReply"
                if (ResponseModePolicy.shouldSpeak(responseMode, voiceEnabled) && speechReady) { avatarSpeechText = instantReply; speech.speak(instantReply, TextToSpeech.QUEUE_FLUSH, null, "nexa-instant-reply") }
            } else if (aiReady) {
                busy = true
                liveResponse = ""
                val recentContext = previousConversation.takeLast(8).joinToString("\n")
                val localEvidence = knowledgeMatches.take(if (questionPlan.isMultiPart) 5 else 3).joinToString("\n") { match ->
                    "• ${match.entry.title}: ${match.entry.body.take(700)}"
                }.take(if (questionPlan.isMultiPart) 3500 else 2600)
                val planningGuidance = questionPlan.toPromptSection() + "\n" + DomainContextRouter.promptSection(contextualQuestion)
                val evidenceSection = if (localEvidence.isBlank()) {
                    "No encontré fichas locales suficientemente relacionadas; responde con tus conocimientos generales y reconoce cualquier incertidumbre."
                } else {
                    val translationGuidance = if (nitroMatches.isNotEmpty()) {
                        "Parte de la evidencia procede del manual de servicio del Dodge Nitro 2007 2WD V6 3.7L y está escrita originalmente en inglés. Explícala y tradúcela al español de México de forma fiel; conserva intactos los códigos DTC, números de parte, valores, unidades, pares de apriete y nombres de conectores. No inventes valores ni conviertas unidades si el manual no lo indica. Si una instrucción o diagrama no aparece en el fragmento, dilo claramente.\n"
                    } else ""
                    translationGuidance + "Fichas de conocimiento local que pueden ayudar (úsalas como evidencia, no inventes detalles que no contienen):\n$localEvidence"
                }
                val relevantPersonalMemories = LocalMemoryStore(prefs).relevantMemories(contextualQuestion, limit = 4)
                val personalMemorySection = if (relevantPersonalMemories.isEmpty()) "" else
                    "Recuerdos personales que el usuario pidió guardar explícitamente (úsalos solo si ayudan a personalizar esta respuesta; no los presentes como hechos verificados externamente):\n" +
                        relevantPersonalMemories.joinToString("\n") { "• $it" }
                val relevantTaughtFacts = LocalLearningStore(prefs)
                    .relevantKnowledge(contextualQuestion, limit = 4)
                    .map { it.title + ": " + it.body }
                val taughtKnowledgeSection = if (relevantTaughtFacts.isEmpty()) "" else
                    "Conocimientos que el usuario enseñó explícitamente a NEXA (úsalos cuando correspondan a la pregunta):\n" +
                        relevantTaughtFacts.joinToString("\n") { "• $it" }
                val intent = LocalCognitionEngine.classify(contextualQuestion).name
                val modelPrompt = LocalPromptComposer.compose(
                    question = contextualQuestion,
                    intent = intent,
                    planningGuidance = planningGuidance,
                    recentContext = recentContext,
                    evidenceSection = evidenceSection,
                    personalMemorySection = personalMemorySection,
                    taughtKnowledgeSection = taughtKnowledgeSection,
                    personaInstruction = "${avatarRole.instruction} Estilo de voz y trato: ${avatarRole.voiceStyle}. ${ResponsePersonalityPolicy.promptInstruction(resolvedPersonalityMode, customPersonality)}"
                )
                localAi.send(
                    modelPrompt,
                    update = { liveResponse = if (LocalAnswerSanitizer.isInternalFailure(it)) "" else ResponsePersonalityPolicy.apply(it, resolvedPersonalityMode) },
                    complete = { answer ->
                        val clean = ResponsePersonalityPolicy.apply(
                            LocalAnswerSanitizer.answerOrFallback(answer, if (nitroMatches.isNotEmpty()) "Encontré información en el manual local del Dodge Nitro, pero no pude procesarla en este intento. Vuelve a preguntarme y lo intentaré otra vez." else knowledgeReply.orEmpty()),
                            resolvedPersonalityMode
                        )
                        messages = messages + "$assistantDisplayName: $clean"
                        busy = false
                        liveResponse = ""
                        if (ResponseModePolicy.shouldSpeak(responseMode, voiceEnabled) && speechReady) { avatarSpeechText = clean; speech.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "nexa-model-reply") }
                    },
                    failed = { error ->
                        val reply = ResponsePersonalityPolicy.apply(LocalAnswerSanitizer.friendlyFailure(error), resolvedPersonalityMode)
                        messages = messages + "$assistantDisplayName: $reply"
                        busy = false
                        liveResponse = ""
                        if (ResponseModePolicy.shouldSpeak(responseMode, voiceEnabled) && speechReady) { avatarSpeechText = reply; speech.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "nexa-model-error") }
                    }
                )
            } else {
                val fallback = ResponsePersonalityPolicy.apply(
                    "Para responder preguntas abiertas y conversar contigo necesito que instales primero el cerebro local. Pulsa «Instalar cerebro conversacional».",
                    resolvedPersonalityMode
                )
                messages = messages + "$assistantDisplayName: $fallback"
                if (ResponseModePolicy.shouldSpeak(responseMode, voiceEnabled) && speechReady) { avatarSpeechText = fallback; speech.speak(fallback, TextToSpeech.QUEUE_FLUSH, null, "nexa-local-fallback") }
            }
            }
        }
    }

    MaterialTheme {
        if (showPersonalityDialog) {
            AlertDialog(
                onDismissRequest = { showPersonalityDialog = false },
                title = { Text("Personalidad de NEXA") },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Elige cómo quieres que NEXA se exprese. Su conocimiento y sus funciones permanecen iguales.")
                        ResponsePersonalityPolicy.modes.forEach { (key, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = personalityModeDraft == key,
                                    onClick = { personalityModeDraft = key }
                                )
                                Text(label)
                            }
                        }
                        if (personalityModeDraft == "CUSTOM") {
                            OutlinedTextField(
                                value = customPersonalityDraft,
                                onValueChange = { customPersonalityDraft = it.take(400) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Describe la personalidad") },
                                placeholder = { Text("Ej. como un amigo bromista, directo y muy paciente…") },
                                minLines = 3,
                                maxLines = 5
                            )
                            Text("Máximo 400 caracteres. Se aplicará al estilo, no cambiará las respuestas ni las acciones.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        personalityMode = personalityModeDraft
                        customPersonality = customPersonalityDraft.trim()
                        prefs.edit()
                            .putString("personalityMode", personalityMode)
                            .putString("customPersonality", customPersonality)
                            .apply()
                        showPersonalityDialog = false
                    }) { Text("Guardar modo") }
                },
                dismissButton = {
                    TextButton(onClick = { showPersonalityDialog = false }) { Text("Cancelar") }
                }
            )
        }
        Scaffold(
            topBar = {
                Row(
                    Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Box {
                        IconButton(onClick = { immersiveMenuExpanded = true }) {
                            Text("⋮", style = MaterialTheme.typography.headlineMedium)
                        }
                        DropdownMenu(
                            expanded = immersiveMenuExpanded,
                            onDismissRequest = { immersiveMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Limpiar pantalla") },
                                onClick = { immersiveMenuExpanded = false; showClearHistoryDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Casa inteligente · Roku, luces y clima") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    showCasaSettings = true
                                    casaUrl = CasaHomeAssistantSettings.load(context)?.baseUrl.orEmpty()
                                    casaToken = CasaHomeAssistantSettings.load(context)?.token.orEmpty()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Escanea mi Wi-Fi · dispositivos detectados") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    showCasaSettings = true
                                    casaUrl = CasaHomeAssistantSettings.load(context)?.baseUrl.orEmpty()
                                    casaToken = CasaHomeAssistantSettings.load(context)?.token.orEmpty()
                                    casaStatus = "Escaneando la red local…"
                                    casaWorking = true
                                    coroutineScope.launch {
                                        val hosts = runCatching { CasaLanScanner.scan(context) }.getOrDefault(emptyList())
                                        casaEntities = hosts.map { host ->
                                            "Equipo ${host.address} · puertos ${host.openPorts.joinToString(", ")}"
                                        }
                                        casaStatus = if (hosts.isEmpty())
                                            "No encontré equipos que respondieran en los puertos revisados. Esto no significa que no haya celulares conectados: muchos no responden a sondeos."
                                        else
                                            "NEXA detectó ${hosts.size} equipos que respondieron. El escaneo es parcial y no obtiene nombres ni direcciones MAC."
                                        casaWorking = false
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Cambiar nombre o avatar") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    setupAssistantName = assistantName
                                    setupNickname = assistantNickname
                                    showGenderSetup = true
                                }
                            )
                            Text(
                                "Cómo responde NEXA",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge
                            )
                            DropdownMenuItem(
                                text = { Text("Modo de respuesta · ${ResponsePersonalityPolicy.label(personalityMode)}") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    personalityModeDraft = personalityMode
                                    customPersonalityDraft = customPersonality
                                    showPersonalityDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (responseMode == "VOICE") "✓ Solo hablar" else "Solo hablar") },
                                onClick = { responseMode = "VOICE"; prefs.edit().putString("responseMode", "VOICE").apply() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (responseMode == "TEXT") "✓ Solo escribir" else "Solo escribir") },
                                onClick = { responseMode = "TEXT"; prefs.edit().putString("responseMode", "TEXT").apply() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (responseMode == "BOTH") "✓ Hablar y escribir" else "Hablar y escribir") },
                                onClick = { responseMode = "BOTH"; prefs.edit().putString("responseMode", "BOTH").apply() }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text("Mostrar lo que escribo: ${if (showUserMessages) "Activado" else "Desactivado"}")
                                },
                                onClick = {
                                    showUserMessages = !showUserMessages
                                    prefs.edit().putBoolean("showUserMessages", showUserMessages).apply()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (wakeListening) "Detener escucha por nombre" else "Activar escucha por nombre") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    if (wakeListening) {
                                        context.stopService(Intent(context, WakeWordService::class.java))
                                        wakeListening = false
                                        wakeStatus = "Deteniendo escucha…"
                                        prefs.edit().putBoolean("wakeListening", false).apply()
                                    } else if (android.os.Build.VERSION.SDK_INT >= 33 &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                        startWakeService()
                                    } else {
                                        microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(wakeStatus, style = MaterialTheme.typography.labelSmall) },
                                onClick = { immersiveMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(if (voiceEnabled) "Desactivar audio" else "Activar audio") },
                                onClick = {
                                    immersiveMenuExpanded = false
                                    voiceEnabled = !voiceEnabled
                                    prefs.edit().putBoolean("voice", voiceEnabled).apply()
                                }
                            )
                        }
                    }
                    Text(assistantDisplayName, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Text("VIDEOLLAMADA", style = MaterialTheme.typography.labelSmall)
                }
            }
        ) { padding ->
            if (showClearHistoryDialog) {
                AlertDialog(
                    onDismissRequest = { showClearHistoryDialog = false },
                    title = { Text("Borrar conversación y memoria reciente") },
                    text = { Text("Se borrarán del teléfono el historial visible y el contexto reciente guardado por NEXA. Esta acción no se puede deshacer.") },
                    confirmButton = {
                        TextButton(onClick = {
                            messages = listOf("$assistantDisplayName: Historial borrado. Empezamos de nuevo.")
                            prefs.edit().putString("messages", "[]").putString("voice_messages", "[]").apply()
                            showClearHistoryDialog = false
                        }) { Text("Borrar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancelar") }
                    }
                )
            }
            if (showCasaSettings) {
                AlertDialog(
                    onDismissRequest = { if (!casaWorking) showCasaSettings = false },
                    title = { Text("NEXA CASA · Control inteligente") },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("PUENTE WINDOWS NEXA CASA", style = MaterialTheme.typography.titleSmall)
                            Text("Conecta la laptop donde instalaste NEXA CASA. El puente funciona en el puerto 8766; no modifica SEBAS PLAY (8787). La dirección y el token se guardan cifrados en este teléfono.")
                            OutlinedTextField(
                                value = bridgeUrl,
                                onValueChange = { bridgeUrl = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Dirección de la laptop · puerto 8766") },
                                placeholder = { Text("http://192.168.1.5:8766") },
                                singleLine = true
                            )
                            Text("En Windows abre C:\\Program Files\\NEXA CASA\\nexa-casa.ini y copia el valor que aparece después de token=. La laptop y el teléfono deben estar conectados a la misma Wi-Fi.", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(
                                value = bridgeToken,
                                onValueChange = { bridgeToken = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Token de nexa-casa.ini") },
                                placeholder = { Text("Pega el token generado en Windows") },
                                singleLine = true,
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    enabled = !bridgeWorking && bridgeUrl.isNotBlank() && bridgeToken.length >= 24,
                                    onClick = {
                                        runCatching { CasaBridgeSettings.save(context, bridgeUrl, bridgeToken) }
                                            .onSuccess {
                                                bridgeWorking = true
                                                bridgeStatus = "Guardado cifrado. Probando la laptop…"
                                                coroutineScope.launch {
                                                    bridgeStatus = CasaBridgeClient.testConnection(context)
                                                    bridgeWorking = false
                                                }
                                            }
                                            .onFailure { bridgeStatus = it.message ?: "No se pudo guardar el puente." }
                                    }
                                ) { Text("Conectar laptop") }
                                TextButton(
                                    enabled = !bridgeWorking,
                                    onClick = {
                                        bridgeWorking = true
                                        coroutineScope.launch {
                                            bridgeDevices = CasaBridgeClient.listDevices(context)
                                            bridgeStatus = if (bridgeDevices.isEmpty())
                                                "La laptop no devolvió dispositivos UPnP/SSDP. Comprueba que el servicio esté activo y que los equipos anuncien UPnP."
                                            else "La laptop encontró " + bridgeDevices.size + " dispositivos UPnP/SSDP."
                                            bridgeWorking = false
                                        }
                                    }
                                ) { Text("Buscar desde laptop") }
                            }
                            Text(bridgeStatus, style = MaterialTheme.typography.bodySmall)
                            TextButton(
                                enabled = !bridgeWorking,
                                onClick = {
                                    CasaBridgeSettings.clear(context)
                                    bridgeUrl = ""
                                    bridgeToken = ""
                                    bridgeDevices = emptyList()
                                    bridgeStatus = "Puente Windows desconectado."
                                }
                            ) { Text("Desconectar laptop") }
                            bridgeDevices.take(20).forEach { Text("• " + it.displayLine(), style = MaterialTheme.typography.bodySmall) }
                            if (bridgeDevices.size > 20) Text("Se muestran los primeros 20.", style = MaterialTheme.typography.labelSmall)
                            HorizontalDivider()
                            Text("HOME ASSISTANT", style = MaterialTheme.typography.titleSmall)
                            Text("La conexión Home Assistant es independiente. Úsala si ya tienes una instancia compatible para luces, enchufes y clima.")
                            OutlinedTextField(
                                value = casaUrl,
                                onValueChange = { casaUrl = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Dirección local de Home Assistant") },
                                placeholder = { Text("http://homeassistant.local:8123") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = casaToken,
                                onValueChange = { casaToken = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Token de acceso de larga duración") },
                                placeholder = { Text("Pega aquí tu token") },
                                singleLine = true,
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    enabled = !casaWorking && casaUrl.isNotBlank() && casaToken.isNotBlank(),
                                    onClick = {
                                        runCatching { CasaHomeAssistantSettings.save(context, casaUrl, casaToken) }
                                            .onSuccess {
                                                casaStatus = "Configuración guardada cifrada. Probando conexión…"
                                                casaWorking = true
                                                coroutineScope.launch {
                                                    casaStatus = CasaHomeAssistantClient.testConnection(context)
                                                    casaWorking = false
                                                }
                                            }
                                            .onFailure { casaStatus = it.message ?: "No se pudo guardar la configuración." }
                                    }
                                ) { Text("Guardar y probar") }
                                TextButton(
                                    enabled = !casaWorking,
                                    onClick = {
                                        casaWorking = true
                                        coroutineScope.launch {
                                            val hosts = runCatching { CasaLanScanner.scan(context) }.getOrDefault(emptyList())
                                            casaEntities = hosts.map { host ->
                                                "Equipo ${host.address} · puertos ${host.openPorts.joinToString(", ")}"
                                            }
                                            casaStatus = if (hosts.isEmpty())
                                                "No encontré equipos que respondieran en los puertos revisados. Los celulares pueden estar conectados y no responder."
                                            else
                                                "NEXA detectó ${hosts.size} equipos. Escaneo parcial: no obtiene nombres ni MAC."
                                            casaWorking = false
                                        }
                                    }
                                ) { Text("Escanear dispositivos Wi-Fi") }
                                TextButton(
                                    enabled = !casaWorking,
                                    onClick = {
                                        casaWorking = true
                                        coroutineScope.launch {
                                            val roku = runCatching { RokuEcpClient.discover(context) }.getOrDefault(emptyList())
                                            val services = runCatching { CasaNetworkDiscovery.discover(context) }.getOrDefault(emptyList())
                                            val integrated = runCatching { CasaHomeAssistantClient.listEntities(context) }.getOrDefault(emptyList())
                                            casaEntities = roku.map { "Roku: ${it.displayName} · ${it.host}" } +
                                                services.map { "${it.category}: ${it.name}${it.host?.let { host -> " · $host" } ?: ""}" } +
                                                integrated.map { "Home Assistant: $it" }
                                            casaStatus = if (casaEntities.isEmpty()) "No se detectaron servicios anunciados ni entidades integradas. Esto no confirma que el Wi-Fi esté vacío."
                                                else "NEXA detectó ${casaEntities.size} servicios o entidades. No es un inventario completo del router."
                                            casaWorking = false
                                        }
                                    }
                                ) { Text("Buscar en la red") }
                                TextButton(
                                    enabled = !casaWorking,
                                    onClick = {
                                        casaWorking = true
                                        coroutineScope.launch {
                                            casaStatus = runCatching { CasaRouterLocal.status(context) }
                                                .getOrElse { "No pude revisar el módem: ${it.localizedMessage ?: "error de red"}" }
                                            casaWorking = false
                                        }
                                    }
                                ) { Text("Detectar módem") }
                                TextButton(
                                    enabled = !casaWorking,
                                    onClick = {
                                        casaWorking = true
                                        coroutineScope.launch {
                                            casaStatus = runCatching { CasaRouterLocal.openAdmin(context) }
                                                .getOrElse { "No pude abrir el panel del módem: ${it.localizedMessage ?: "error"}" }
                                            casaWorking = false
                                        }
                                    }
                                ) { Text("Abrir panel del módem") }
                            }
                            Text(casaStatus, style = MaterialTheme.typography.bodySmall)
                            if (casaEntities.isNotEmpty()) {
                                Text("Dispositivos detectados en la red", style = MaterialTheme.typography.titleSmall)
                                casaEntities.take(40).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                if (casaEntities.size > 40) Text("Se muestran los primeros 40.", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                "El escaneo local solo muestra equipos que responden a puertos de red comunes; puede omitir celulares. Para ver todos los clientes y bloquear o desbloquear uno, el módem debe permitir acceso autenticado a su panel. NEXA no simula bloqueos ni desconecta equipos sin autorización.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCasaSettings = false }) { Text("Cerrar") }
                    },
                    dismissButton = {
                        TextButton(
                            enabled = !casaWorking,
                            onClick = {
                                CasaHomeAssistantSettings.clear(context)
                                casaUrl = ""
                                casaToken = ""
                                casaEntities = emptyList()
                                casaStatus = "Integración de Home Assistant desconectada."
                            }
                        ) { Text("Desconectar") }
                    }
                )
            }
            if (showGenderSetup) {
                AlertDialog(onDismissRequest = { }, title = { Text("Personaliza a tu asistente") }, text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Elige cómo quieres que se llame, ponle un apodo si quieres y selecciona su apariencia.")
                        OutlinedTextField(
                            value = setupAssistantName,
                            onValueChange = { setupAssistantName = it.take(30) },
                            label = { Text("Nombre del asistente") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = setupNickname,
                            onValueChange = { setupNickname = it.take(30) },
                            label = { Text("Apodo (opcional)") },
                            singleLine = true
                        )
                        Text("Apariencia y voz")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FilterChip(selected = selectedGender == "Mujer", onClick = { selectedGender = "Mujer" }, label = { Text("Mujer") })
                            FilterChip(selected = selectedGender == "Hombre", onClick = { selectedGender = "Hombre" }, label = { Text("Hombre") })
                        }
                    }
                }, confirmButton = {
                    TextButton(onClick = {
                        assistantName = setupAssistantName.trim().ifBlank { "NEXA" }
                        assistantNickname = setupNickname.trim()
                        prefs.edit()
                            .putString("assistantName", assistantName)
                            .putString("nickname", assistantNickname)
                            .putString("gender", selectedGender)
                            .putBoolean("profileSetupComplete", true)
                            .apply()
                        if (messages.size == 1 && messages.first().contains("Soy tu asistente")) {
                            val savedDisplayName = assistantNickname.trim().ifBlank {
                                assistantName.trim().ifBlank { "NEXA" }
                            }
                            val greeting = "¡Hola! Soy $savedDisplayName. Pregúntame lo que quieras; no necesitas elegir ningún tema."
                            messages = listOf("$savedDisplayName: $greeting")
                        }
                        showGenderSetup = false
                    }) { Text("Guardar y continuar") }
                })
            }
            Box(Modifier.fillMaxSize().padding(padding)) {
                AvatarPortrait(
                    visual = avatarVisual,
                    fallback = avatarFace,
                    mouthOpen = avatarMouthOpen,
                    mouthViseme = avatarMouthViseme,
                    modifier = Modifier.fillMaxSize()
                )
                if (showConversationPanel) {
                    Surface(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                            .fillMaxWidth().fillMaxHeight(0.62f).padding(horizontal = 8.dp, vertical = 8.dp)
                            .imePadding(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 8.dp
                    ) {
                    Column(
                        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages.filter { (showUserMessages || !it.startsWith("Tú:")) && (responseMode != "VOICE" || it.startsWith("Tú:")) }) { line ->
                        val isUser = line.startsWith("Tú:")
                        Surface(
                            color = if (isUser) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(if (isUser) 0.88f else 1f)
                        ) {
                            Text(
                                line.substringAfter(":").trim(),
                                Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    if (responseMode != "VOICE" && busy && liveResponse.isNotBlank()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(liveResponse, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    if (busy && liveResponse.isBlank()) {
                        item { Text("$assistantDisplayName está pensando…", style = MaterialTheme.typography.bodySmall) }
                    }
                }
                if (!aiReady) {
                    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Text(aiStatus, style = MaterialTheme.typography.bodySmall)
                        if (downloadProgress in 1..99) {
                            LinearProgressIndicator(
                                progress = { downloadProgress / 100f },
                                modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
                            )
                        }
                        if (!brainWorking) {
                            if (!localAi.hasModel()) {
                                Button(onClick = installBrain, modifier = Modifier.fillMaxWidth()) {
                                    Text("Instalar cerebro conversacional · 647 MB")
                                }
                            } else {
                                TextButton(onClick = startBrainSetup) {
                                    Text("Cargar cerebro local")
                                }
                            }
                        }
                    }
                }
                TextButton(
                    onClick = { knowledgePicker.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "application/zip", "application/x-zip-compressed")) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("🧠 Ampliar biblioteca local · ${allKnowledge.size} fichas") }
                Text(knowledgeStatus, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Pregúntame lo que quieras…") },
                    enabled = !busy,
                    maxLines = 5,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Send
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSend = { sendMessage() }
                    ),
                    trailingIcon = {
                        TextButton(
                            onClick = { sendMessage() },
                            enabled = prompt.isNotBlank() && !busy
                        ) {
                            Text("Enviar")
                        }
                    }
                )
                Text(
                    if (aiReady) "Toca el cuadro para escribir. Pulsa Enviar en el teclado o aquí; NEXA volverá a pantalla completa."
                    else "Puedes escribir mientras NEXA termina de preparar su cerebro local.",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                )
                    }
                    }
                } else {
                    ExtendedFloatingActionButton(
                        onClick = { showConversationPanel = true },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(bottom = 20.dp),
                        text = { Text("Mostrar conversación") },
                        icon = { Text("💬") }
                    )
                }
            }
        }
    }
}