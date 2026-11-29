package com.eleazarcompany.nexaai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NexaApp() } } }

@Composable fun NexaApp() {
 var screen by remember { mutableStateOf("Inicio") }; var gender by remember { mutableStateOf("Mujer") }; var assistantName by remember { mutableStateOf("NEXA") }; var nickname by remember { mutableStateOf("") }; var userName by remember { mutableStateOf("") }; var prompt by remember { mutableStateOf("") }; var messages by remember { mutableStateOf(listOf("NEXA: La interfaz está lista. El motor de IA se integrará en una siguiente etapa.")) }
 MaterialTheme { Scaffold(bottomBar={ NavigationBar { listOf("Inicio","Chat","Biblioteca","Perfil").forEach { NavigationBarItem(selected=screen==it,onClick={screen=it},label={Text(it)},icon={Text(when(it){"Inicio"->"⌂";"Chat"->"✦";"Biblioteca"->"▤";else->"☺"})}) } } }) { pad -> Column(Modifier.padding(pad).fillMaxSize().padding(18.dp)) {
 Text("NEXA AI",style=MaterialTheme.typography.headlineLarge); Text("ELEAZAR COMPANY • Inteligencia sin fronteras",style=MaterialTheme.typography.bodySmall); Spacer(Modifier.height(16.dp))
 when(screen) {
 "Inicio" -> { Text("Tu universo de conocimiento",style=MaterialTheme.typography.titleLarge); Spacer(Modifier.height(12.dp)); Text("Asistente local • Biblioteca offline • Internet opcional"); Spacer(Modifier.height(16.dp)); listOf("Conversar con NEXA","Mundo DJ","Sexualidad y salud sexual","Aprendizaje","Tecnología","Salud y bienestar","Creatividad","Herramientas personales").forEach { ElevatedButton(onClick={screen=if(it.startsWith("Conversar")) "Chat" else "Biblioteca"},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp)){Text(it)} } }
 "Perfil" -> { Text("Personaliza tu asistente",style=MaterialTheme.typography.titleLarge); Spacer(Modifier.height(12.dp)); Text("Presentación"); Row { listOf("Hombre","Mujer").forEach { ChoiceChip(selected=gender==it,onClick={gender=it},label={Text(it)}) } }; OutlinedTextField(assistantName,{assistantName=it},label={Text("Nombre del asistente")},modifier=Modifier.fillMaxWidth()); OutlinedTextField(nickname,{nickname=it},label={Text("Apodo (opcional)")},modifier=Modifier.fillMaxWidth()); OutlinedTextField(userName,{userName=it},label={Text("Tu nombre (opcional)")},modifier=Modifier.fillMaxWidth()); Text("La selección de avatar y voz se habilitará en una etapa posterior.") }
 "Biblioteca" -> { Text("Biblioteca NEXA",style=MaterialTheme.typography.titleLarge); Text("Secciones y paquetes de conocimiento"); listOf("Conocimiento general","Mundo DJ: técnicas, BPM, mezclas y equipo","Sexualidad: anatomía, consentimiento, placer y salud sexual","Ciencia y tecnología","Educación e idiomas","Salud: información educativa","Vida cotidiana","Creatividad","Asistente personal","Paquetes offline (próximamente)").forEach { ListItem(headlineContent={Text(it)}, supportingContent={Text("Contenido previsto para consulta y aprendizaje")}) } }
 else -> { Text("Chat",style=MaterialTheme.typography.titleLarge); LazyColumn(Modifier.weight(1f)) { items(messages){Text(it,Modifier.padding(vertical=8.dp))} }; OutlinedTextField(prompt,{prompt=it},modifier=Modifier.fillMaxWidth(),label={Text("Escribe tu mensaje")}); Button(onClick={if(prompt.isNotBlank()){messages=messages+("Tú: "+prompt); messages=messages+("NEXA: La conversación aún no está conectada al modelo de IA.");prompt=""}},modifier=Modifier.fillMaxWidth()){Text("Enviar")} }
 } } } }
}
