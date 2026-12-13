package br.com.fitevolution

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import android.view.View
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class MainActivity : Activity() {
 private val prefs by lazy { getSharedPreferences("fitness", MODE_PRIVATE) }
 private lateinit var body: LinearLayout
 private val today get() = LocalDate.now().toString()
 private fun records() = JSONArray(prefs.getString("records", "[]"))
 private fun goal(key:String, fallback:String) = prefs.getString(key,fallback) ?: fallback
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); screen("Resumo") }
 private fun label(s:String, size:Float=16f) { body.addView(TextView(this).apply { text=s; textSize=size; setTextColor(Color.WHITE); setPadding(0,12,0,12) }) }
 private fun button(s:String, action:()->Unit) { body.addView(Button(this).apply { text=s; setOnClickListener { action() } }) }
 private fun field(h:String, numeric:Boolean=false, initial:String=""):EditText = EditText(this).apply { hint=h; setText(initial); if(numeric) inputType=InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; body.addView(this) }
 private fun save(type:String, values:Map<String,String>) { val a=records(); val o=JSONObject(); o.put("tipo",type); o.put("data",today); values.forEach { (k,v)->o.put(k,v) }; a.put(o); prefs.edit().putString("records",a.toString()).apply(); Toast.makeText(this,"Registro salvo",Toast.LENGTH_SHORT).show(); screen("Resumo") }
 private fun number(e:EditText):Double? = e.text.toString().replace(',','.').toDoubleOrNull()?.takeIf { it.isFinite() && it>=0 }
 private fun invalid(){ Toast.makeText(this,"Confira os campos numéricos e obrigatórios",Toast.LENGTH_SHORT).show() }
 private fun screen(page:String) {
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(19,23,28)); setPadding(16,32,16,16) }; setContentView(root)
  root.addView(TextView(this).apply { text="FIT EVOLUTION  •  $page"; textSize=23f; setTextColor(Color.rgb(100,220,175)); setPadding(0,12,0,16) })
  val nav=HorizontalScrollView(this); val bar=LinearLayout(this); nav.addView(bar); root.addView(nav)
  listOf("Resumo","Dieta","Musculação","Corrida","Peso","Histórico","Metas").forEach { p->bar.addView(Button(this).apply { text=p; setOnClickListener { screen(p) } }) }
  val scroll=ScrollView(this); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }; scroll.addView(body)
  when(page){
   "Resumo"->{ val a=records(); var kcal=0.0; var protein=0.0; var carbs=0.0; var fat=0.0; var km=0.0; var weight=goal("initial","92").toDoubleOrNull()?:92.0; var sets=0
    for(i in 0 until a.length()){ val r=a.getJSONObject(i); if(r.optString("tipo")=="Peso") weight=r.optDouble("kg",weight); if(r.optString("data")!=today) continue; when(r.optString("tipo")){"Dieta"->{kcal+=r.optDouble("kcal",0.0); protein+=r.optDouble("proteína",0.0); carbs+=r.optDouble("carboidrato",0.0); fat+=r.optDouble("gordura",0.0)}; "Corrida"->km+=r.optDouble("km",0.0); "Musculação"->sets+=r.optInt("séries",0)} }
    label("Hoje • $today"); label("Calorias: $kcal / ${goal("kcal","2350")} kcal",22f); val target=goal("kcal","2350").toDoubleOrNull()?:2350.0; body.addView(ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply { max=100; progress=(100*kcal/target).toInt().coerceIn(0,100) }); label("Proteína: $protein g | Carboidratos: $carbs g | Gorduras: $fat g"); label("Corrida hoje: $km km • Séries: $sets"); label("Peso: $weight kg • Meta: ${goal("target","75")} kg",22f)
    val weights=(0 until a.length()).map { a.getJSONObject(it) }.filter { it.optString("tipo")=="Peso" }.takeLast(10); if(weights.isNotEmpty()){label("Últimos registros de peso"); weights.forEach { label("${it.optString("data")} — ${it.optString("kg")} kg") }} }
   "Dieta"->{ label("Registrar refeição"); val meal=field("Refeição / alimentos"); val k=field("Calorias (kcal)",true); val p=field("Proteína (g)",true); val c=field("Carboidratos (g)",true); val f=field("Gorduras (g)",true); button("Salvar refeição"){ if(meal.text.isBlank()||listOf(k,p,c,f).any{number(it)==null}) invalid() else save(page,mapOf("refeição" to meal.text.toString(),"kcal" to number(k).toString(),"proteína" to number(p).toString(),"carboidrato" to number(c).toString(),"gordura" to number(f).toString())) } }
   "Musculação"->{ label("Sugestão de divisão: A peito/tríceps, B costas/bíceps, C pernas; repetir conforme recuperação. Ajuste com profissional."); val e=field("Exercício"); val s=field("Séries",true); val r=field("Repetições",true); val w=field("Carga (kg)",true); button("Salvar exercício"){if(e.text.isBlank()||listOf(s,r,w).any{number(it)==null}||number(s)!!%1!=0.0||number(r)!!%1!=0.0) invalid() else save(page,mapOf("exercício" to e.text.toString(),"séries" to number(s)!!.toInt().toString(),"repetições" to number(r)!!.toInt().toString(),"carga" to number(w).toString()))} }
   "Corrida"->{ label("Meta: 21 km • planejamento indicativo, sem prazo obrigatório. Só avance sem dor e com recuperação adequada."); val d=field("Distância (km)",true); val t=field("Tempo (minutos)",true); button("Salvar corrida"){val km=number(d); val min=number(t); if(km==null||min==null||km<=0||min<=0) invalid() else save(page,mapOf("km" to km.toString(),"minutos" to min.toString(),"ritmo min/km" to String.format(java.util.Locale.US,"%.2f",min/km)))}; label("Referência de longão semanal (km)"); listOf(4,4,5,4,6,6,7,5,8,9,10,7,11,12,13,9,15,17,12,21).forEachIndexed { i,v->label("Semana ${i+1}: $v km") }; label("Com dor na canela, suspenda a progressão e procure avaliação. Repita semanas ou adie a prova quando necessário.") }
   "Peso"->{ val w=field("Peso atual (kg)",true); button("Salvar peso"){val n=number(w); if(n==null||n<=0) invalid() else save(page,mapOf("kg" to n.toString()))} }
   "Histórico"->{ val a=records(); if(a.length()==0) label("Nenhum registro ainda"); for(i in a.length()-1 downTo 0){val r=a.getJSONObject(i); label("${r.optString("data")} • ${r.optString("tipo")}\n"+r.keys().asSequence().filter{it!="data"&&it!="tipo"}.joinToString(" | "){"$it: ${r.optString(it)}"}); button("Excluir registro ${i+1}"){android.app.AlertDialog.Builder(this).setMessage("Excluir este registro?").setNegativeButton("Cancelar",null).setPositiveButton("Excluir"){_,_-> val updated=records(); updated.remove(i); prefs.edit().putString("records",updated.toString()).apply(); screen(page)}.show()} } }
   "Metas"->{ val k=field("Calorias diárias",true,goal("kcal","2350")); val w=field("Peso inicial",true,goal("initial","92")); val t=field("Peso desejado",true,goal("target","75")); button("Salvar metas"){if(listOf(k,w,t).any{number(it)==null||number(it)!!<=0}) invalid() else {prefs.edit().putString("kcal",number(k).toString()).putString("initial",number(w).toString()).putString("target",number(t).toString()).apply(); screen("Resumo")}} }
  }
 }
}
