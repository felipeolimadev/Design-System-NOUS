package com.felipeserver.nous.spatial.sample

import android.annotation.TargetApi
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousFonts
import com.felipeserver.nous.designsystem.materials.LocalReduceTransparency
import com.felipeserver.nous.designsystem.materials.NousGlassHost
import com.felipeserver.nous.designsystem.materials.NousOpticalQuality
import com.felipeserver.nous.designsystem.spatial.SpatialMaterial
import com.felipeserver.nous.designsystem.spatial.SpatialReferenceOpticalSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.*

private enum class ReferenceQuality { Full, Balanced, Minimal }
private enum class ReferenceBackdrop { Figma, Light, Dark, Checker }
private data class Spec(
    val material: SpatialMaterial, val finish: String, val caption: String,
    val lightId: String, val darkId: String, val height: Int = 78,
    val grain: Double = 0.0, val fiber: Double = 0.0, val relief: Double = 0.0, val laid: Double = 0.0,
    val highlight: Float = 0f, val shade: Float = 0f
) {
    val label: String get() = if (finish == "Default") material.name else "$material / $finish"
    val optical: Boolean get() = material == SpatialMaterial.Frost || material == SpatialMaterial.Optical
    fun id(dark: Boolean) = if (dark) darkId else lightId
}
private val specimens = listOf(
    Spec(SpatialMaterial.Paper, "Smooth", "Smooth · editorial uniforme", "10:4018", "10:4027", 76, .15, .08, 0.0, 0.0),
    Spec(SpatialMaterial.Paper, "FineGrain", "Fine Grain · grão multiescala", "38:2166", "38:2202", 76, .48, .24, .16, 0.0),
    Spec(SpatialMaterial.Paper, "Fiber", "Fiber · fibras orgânicas", "38:2175", "38:2211", 76, .32, .80, .23, 0.0),
    Spec(SpatialMaterial.Paper, "Laid", "Laid · papel vergê", "46:2296", "46:2316", 76, .45, .4, .25, .5),
    Spec(SpatialMaterial.Paper, "Pressed", "Pressed · microrrelevo", "46:2306", "46:2326", 76, .65, .5, .65, 0.0),
    Spec(SpatialMaterial.Porcelain, "Matte", "Matte · corpo cerâmico", "38:2184", "38:2220", highlight = .018f, shade = .025f),
    Spec(SpatialMaterial.Porcelain, "Satin", "Satin · corpo e esmalte", "10:4036", "10:4045", highlight = .05f, shade = .025f),
    Spec(SpatialMaterial.Porcelain, "Glazed", "Glazed · reflexo de esmalte", "38:2193", "38:2229", highlight = .085f, shade = .025f),
    Spec(SpatialMaterial.Frost, "Default", "Difusão alta · borda suave", "10:4054", "10:4063"),
    Spec(SpatialMaterial.Optical, "Default", "Refração · transmissão definida", "10:4072", "10:4081"),
    Spec(SpatialMaterial.Graphite, "Default", "Lamelar · acetinado instrumental", "10:4090", "10:4099", highlight = .055f, shade = .075f),
    Spec(SpatialMaterial.Mineral, "Default", "Pigmento mineral · grão fino", "10:4108", "10:4117", 76, highlight = .024f, shade = .04f)
)

@Composable
internal fun MaterialReferenceLab() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var quality by rememberSaveable { mutableStateOf(ReferenceQuality.Full.name) }
    var backdrop by rememberSaveable { mutableStateOf(ReferenceBackdrop.Figma.name) }
    val spec = specimens[index.coerceIn(specimens.indices)]
    val q = ReferenceQuality.valueOf(quality)
    val bg = ReferenceBackdrop.valueOf(backdrop)
    val dark = NousColors.Canvas.luminance() < .5f
    val uri = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("FIGMA / SPATIAL SURFACE", fontFamily = NousFonts.Interface, color = NousColors.Secondary, fontSize = 12.sp)
        Text("Materiais · R3.3", fontFamily = NousFonts.Editorial, fontSize = 28.sp, color = NousColors.Ink)
        Text("Selecione um dos 12 acabamentos. O tema segue as preferências do laboratório.", fontSize = 12.sp, color = NousColors.Secondary)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            specimens.forEachIndexed { i, entry ->
                FilterChip(selected = index == i, onClick = { index = i }, label = { Text(entry.label) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReferenceQuality.entries.forEach { entry ->
                FilterChip(selected = q == entry, onClick = { quality = entry.name }, label = { Text(entry.name) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReferenceBackdrop.entries.forEach { entry ->
                FilterChip(selected = bg == entry, onClick = { backdrop = entry.name }, label = { Text(entry.name) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            ReferenceSpecimen(spec, q, bg)
        }
        Text("304 × 128 dp · face 276 × " + spec.height + " dp · radius 18 dp · Figma " + spec.id(dark),
            fontSize = 12.sp, color = NousColors.Secondary)
        NousButton({ uri.openUri("https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=" + spec.id(dark).replace(':','-')) }) {
            Text("Abrir mestre no Figma")
        }
        Text("Referência candidata: compare com o mestre. Paridade de pixels e desempenho ainda não certificados.",
            fontSize = 12.sp, color = NousColors.Secondary)
    }
}

@Composable
private fun ReferenceSpecimen(spec: Spec, quality: ReferenceQuality, backdrop: ReferenceBackdrop) {
    val palette = NousColors.current
    val dark = palette.canvas.luminance() < .5f
    val colors = listOf(palette.ink, palette.clay, palette.oliveSoft, palette.surface)
    val shape = RoundedCornerShape(18.dp)
    val base = when (spec.material) {
        SpatialMaterial.Paper -> palette.canvas
        SpatialMaterial.Graphite -> NousDarkPalette.surface
        SpatialMaterial.Mineral -> palette.olive
        else -> palette.surface
    }
    val title = when (spec.material) {
        SpatialMaterial.Graphite -> NousDarkPalette.ink
        SpatialMaterial.Mineral -> if (dark) palette.canvas else palette.surface
        else -> palette.ink
    }
    val caption = when (spec.material) {
        SpatialMaterial.Graphite -> NousDarkPalette.secondary
        SpatialMaterial.Mineral, SpatialMaterial.Frost, SpatialMaterial.Optical -> title
        else -> palette.secondary
    }
    val hardware = LocalView.current.isHardwareAccelerated
    val reduce = LocalReduceTransparency.current
    val density = LocalDensity.current.density
    // Full is a genuine GPU procedural field; no bitmap generation on a successful GPU path.
    val gpuShader = remember(spec, dark, base, title, caption, quality, density, hardware) {
        if (!spec.optical && quality == ReferenceQuality.Full && hardware && Build.VERSION.SDK_INT >= 33) {
            runCatching { ReferenceGpu.procedural(spec, dark, base, title, caption, density) }.getOrNull()
        } else null
    }
    val bitmap by produceState<Bitmap?>(null, spec, dark, quality, base, title, caption, gpuShader) {
        value = null
        if (!spec.optical && quality != ReferenceQuality.Minimal && gpuShader == null) {
            value = withContext(Dispatchers.Default) { ReferenceTexture.tile(spec, dark, base, title, caption) }
        }
    }
    val shader = remember(gpuShader, bitmap, density) {
        gpuShader ?: bitmap?.let { b ->
            BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(density * .5f, density * .5f) })
            }
        }
    }
    val backend = when {
        spec.optical && (quality == ReferenceQuality.Minimal || reduce || Build.VERSION.SDK_INT < 33 || !hardware) -> "Opaque fallback"
        spec.optical -> "Haze solicitado"
        quality == ReferenceQuality.Minimal -> "Pigmento"
        gpuShader != null -> "AGSL procedural · GPU"
        bitmap == null -> "Gerando textura em cache"
        else -> "Textura em cache · fallback"
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(backend, fontSize = 12.sp, color = palette.secondary)
        NousGlassHost(Modifier.width(304.dp).height(128.dp).testTag("figma-material-" + spec.id(dark)), background = {
            Canvas(Modifier.fillMaxSize()) {
                when (backdrop) {
                    ReferenceBackdrop.Figma -> colors.forEachIndexed { i, color ->
                        drawRect(color, topLeft = Offset(size.width * i / 4, 0f),
                            size = androidx.compose.ui.geometry.Size(size.width / 4, size.height))
                    }
                    ReferenceBackdrop.Light -> drawRect(Color.White)
                    ReferenceBackdrop.Dark -> drawRect(Color.Black)
                    ReferenceBackdrop.Checker -> for (y in 0..7) for (x in 0..18) {
                        val cell = 16.dp.toPx()
                        drawRect(if ((x + y) % 2 == 0) palette.ink else palette.surface,
                            topLeft = Offset(x * cell, y * cell), size = androidx.compose.ui.geometry.Size(cell,cell))
                    }
                }
                if (spec.optical && backdrop == ReferenceBackdrop.Figma) repeat(16) { i ->
                    val x = (8 + i * 18).dp.toPx()
                    drawLine(if (i % 2 == 0) palette.ink else palette.surface, Offset(x, 0f),
                        Offset(x, size.height), strokeWidth = 2.dp.toPx(), alpha = .48f)
                }
            }
        }, content = {
            val face = Modifier.align(Alignment.TopStart).offset(x = 14.dp, y = 24.dp)
                .size(276.dp, spec.height.dp)
            val labels: @Composable () -> Unit = {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(spec.material.name, fontFamily = NousFonts.Interface, fontWeight = FontWeight.SemiBold,
                        color = title, fontSize = 16.sp, lineHeight = 24.sp, maxLines = 1)
                    Text(spec.caption, fontFamily = NousFonts.Interface, color = caption,
                        fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1)
                }
            }
            if (spec.optical) {
                val opticalQuality = when (quality) {
                    ReferenceQuality.Full -> NousOpticalQuality.Full
                    ReferenceQuality.Balanced -> NousOpticalQuality.Balanced
                    ReferenceQuality.Minimal -> NousOpticalQuality.Opaque
                }
                SpatialReferenceOpticalSurface(spec.material, opticalQuality, face) { labels() }
            } else {
                val raised = spec.material == SpatialMaterial.Porcelain
                val border = spec.material == SpatialMaterial.Porcelain || spec.material == SpatialMaterial.Graphite
                val high = when {
                    quality == ReferenceQuality.Minimal -> 0f
                    spec.material == SpatialMaterial.Porcelain && dark -> spec.highlight * .55f
                    spec.material == SpatialMaterial.Mineral && dark -> .042f
                    else -> spec.highlight
                }
                val low = when {
                    quality == ReferenceQuality.Minimal -> 0f
                    dark && (spec.material == SpatialMaterial.Porcelain || spec.material == SpatialMaterial.Mineral) -> .022f
                    else -> spec.shade
                }
                Box(face.then(if (raised) Modifier.shadow(2.dp, shape) else Modifier).clip(shape)
                    .then(if (border) Modifier.border(1.dp, if (spec.material == SpatialMaterial.Graphite)
                        NousDarkPalette.border else palette.border, shape) else Modifier)) {
                    Canvas(Modifier.matchParentSize()) {
                        drawRect(base)
                        if (shader != null) drawIntoCanvas { canvas ->
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
                            canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint)
                        }
                        if (gpuShader == null && (high > 0f || low > 0f)) {
                            val safeHigh = min(high, ReferenceTexture.safeAlpha(base, title, caption, true)/255f * .40f)
                            val safeLow = min(low, ReferenceTexture.safeAlpha(base, title, caption, false)/255f * .40f)
                            val glaze = if (raised) arrayOf(0f to Color.White.copy(alpha = safeHigh),
                                .16f to Color.White.copy(alpha = safeHigh * .7f), .4f to Color.White.copy(alpha = safeHigh * .15f),
                                .68f to Color.Transparent, 1f to Color.Black.copy(alpha = safeLow))
                            else arrayOf(0f to Color.White.copy(alpha = safeHigh), .25f to Color.White.copy(alpha = safeHigh * .25f),
                                .62f to Color.Transparent, 1f to Color.Black.copy(alpha = safeLow))
                            drawRect(Brush.verticalGradient(*glaze))
                        }
                    }
                    labels()
                }
            }
        })
    }
}

/** Original NOUS analytic fields. No imported source or input image. Coordinates are dp,
 * high spatial frequencies attenuate at low pixel density. All shading is combined and
 * bounded before it touches the semantic pigment; content never enters the shader.
 * The Figma reference is a baked texture and therefore not bit-identical.
 */
@TargetApi(33)
private object ReferenceGpu {
    fun procedural(spec: Spec, dark: Boolean, base: Color, title: Color, caption: Color, density: Float): Shader {
        val kind = when(spec.material) {
            SpatialMaterial.Paper -> 0f
            SpatialMaterial.Porcelain -> 1f
            SpatialMaterial.Graphite -> 2f
            SpatialMaterial.Mineral -> 3f
            else -> error("Optical materials use Haze")
        }
        val roughness = when(spec.finish) {
            "Matte" -> .82f
            "Satin" -> .46f
            "Glazed" -> .18f
            else -> .5f
        }
        val black = ReferenceTexture.safeAlpha(base, title, caption, false)/255f
        val white = ReferenceTexture.safeAlpha(base, title, caption, true)/255f
        return RuntimeShader(PROGRAM).apply {
            setColorUniform("pigment", base.toArgb())
            setFloatUniform("extent", 276f, spec.height.toFloat())
            setFloatUniform("pixelDensity", density.coerceAtLeast(.5f))
            setFloatUniform("kind", kind)
            setFloatUniform("preset", spec.grain.toFloat(), spec.fiber.toFloat(), spec.relief.toFloat(), spec.laid.toFloat())
            setFloatUniform("finish", roughness, if(dark) 1f else 0f, spec.highlight, spec.shade)
            setFloatUniform("safe", black, white)
        }
    }
    private val PROGRAM = """
        layout(color) uniform half4 pigment;
        uniform float2 extent;
        uniform float pixelDensity;
        uniform float kind;
        uniform float4 preset;
        uniform float4 finish;
        uniform float2 safe;

        // Stable, arithmetic hash; bounded coordinates avoid precision loss on mobile.
        float hash2(float2 p) {
            p = fract(p * float2(0.1031, 0.11369));
            p += dot(p, p.yx + float2(19.19, 19.19));
            return fract((p.x + p.y) * p.x);
        }
        // Value and analytic spatial derivatives of cubic interpolated lattice noise.
        float3 field(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f*f*(3.0-2.0*f);
            float2 d = 6.0*f*(1.0-f);
            float a = hash2(i);
            float b = hash2(i+float2(1.0,0.0));
            float c = hash2(i+float2(0.0,1.0));
            float e = hash2(i+float2(1.0,1.0));
            return float3(mix(mix(a,b,u.x),mix(c,e,u.x),u.y)-0.5,
              d.x*mix(b-a,e-c,u.y),d.y*mix(c-a,e-b,u.x));
        }
        float band(float frequency) {
            return 1.0-smoothstep(0.32,0.5,frequency/pixelDensity);
        }
        float grain(float2 p, float f) {
            return band(f)*field(p*f).x;
        }
        float paper(float2 p) {
            float density = .55*grain(p,.025)+.30*grain(p,.05)+.15*grain(p,.10);
            float grit = .30*grain(p,.15)+.30*grain(p,.30)+.25*grain(p,.60)+.15*grain(p,.90);
            float3 a=field(p*.0625);
            float3 b=field(float2(p.x+p.y,p.y-p.x)*.10625);
            float3 c=field(float2(p.y,-p.x)*.18125);
            float3 d=field(float2(2.0*p.x+p.y,2.0*p.y-p.x)*.30625);
            float3 e=field(float2(p.x-p.y,p.x+p.y)*.51875);
            float2 g=.26*a.yz*band(.0625)
                +.24*float2(b.y-b.z,b.y+b.z)*band(.15)
                +.20*float2(-c.z,c.y)*band(.18125)
                +.17*float2(2.0*d.y-d.z,d.y+2.0*d.z)*band(.69)
                +.13*float2(e.y+e.z,-e.y+e.z)*band(.734);
            float fibre=min(1.0,length(g))-.28;
            // A second thin, smoothly warped ridge field gives Fiber its own visual signature.
            float warped=field(p*float2(.10,.52)+float2(0.0,3.0*field(p*.047).x)).x;
            float strands=(1.0-smoothstep(.035,.17,abs(warped)))-.25;
            float2 slopes=.45*field(p*.075).yz+.33*field(p*.15).yz+.22*field(p*.30).yz;
            float relief=dot(slopes,float2(-.342,-.94));
            float laid=sin(6.2831853*p.y/5.0+.35*sin(6.2831853*p.x/40.0))*band(.20);
            return mix(.075,.10,finish.y)*(.42*density+1.65*preset.x*grit
                -preset.y*(.86*fibre+.38*strands)+1.20*preset.z*relief+.42*preset.w*laid);
        }
        float porcelain(float2 p) {
            float y=clamp(p.y/max(extent.y,1.0),0.0,1.0);
            float x=clamp(p.x/max(extent.x,1.0),0.0,1.0);
            float3 body=field(p*.28);
            float grit=band(.55)*field(p*.55).x;
            float rough=finish.x;
            // Body and glaze are separate: broad diffuse response versus a narrow
            // specular lobe whose exponent depends on the finish.
            float distance=abs(y-.13+.055*sin(x*3.14159)+body.y*.018*rough);
            float lobe=exp(-distance*distance/max(.002,rough*rough*.24));
            float glaze=finish.z*(.45+.55*(1.0-rough))*lobe;
            float rim=exp(-y*36.0)*finish.z*.28;
            return body.x*.032*rough+grit*.035*rough+glaze+rim-finish.w*y*y;
        }
        float graphite(float2 p) {
            float y=clamp(p.y/max(extent.y,1.0),0.0,1.0);
            float2 q=float2(p.x+.18*p.y,p.y);
            float lamella=field(q*float2(.095,.52)).x*band(.52);
            float3 planes=field(q*float2(.038,.19));
            float t=(y-.25)*3.3;
            float sheen=exp(-t*t)*.045;
            return .13*lamella+.048*planes.x+.022*planes.z+sheen-finish.w*y*y;
        }
        float mineral(float2 p) {
            float2 q=p+float2(field(p*.045).x,field(p*.055+float2(12.0,9.0)).x)*9.0;
            float2 cell=floor(q*.18);
            float2 f=fract(q*.18);
            float nearest=3.0,second=3.0;
            float pigmentCell=0.0;
            for(int j=-1;j<=1;j++){
                for(int i=-1;i<=1;i++){
                    float2 off=float2(float(i),float(j));
                    float2 seed=cell+off;
                    float2 v=off+float2(hash2(seed),hash2(seed+float2(17.0,29.0)))-f;
                    float dist=dot(v,v);
                    if(dist<nearest){second=nearest;nearest=dist;pigmentCell=hash2(seed+float2(8.0,4.0));}
                    else {second=min(second,dist);}
                }
            }
            float seam=1.0-smoothstep(.018,.14,second-nearest);
            float sediment=field(q*.035).x;
            float fine=grain(p,.57);
            return .055*(pigmentCell-.5)-.018*seam+.035*sediment+.045*fine;
        }
        half4 main(float2 coord) {
            float2 p=coord/max(pixelDensity,.5);
            float a=0.0;
            if(kind<.5) a=paper(p);
            else if(kind<1.5) a=porcelain(p);
            else if(kind<2.5) a=graphite(p);
            else a=mineral(p);
            // Keep the contrast limit in the same sRGB source-over model as the CPU reference.
            a=clamp(a,-safe.x,safe.y);
            float3 rgb=mix(float3(pigment.rgb),float3(a>=0.0?1.0:0.0),abs(a));
            return half4(half3(rgb),1.0);
        }
    """.trimIndent()
}

private object ReferenceTexture {
    private const val N = 320
    private const val SEED = 42
    private val cache = LruCache<String, Bitmap>(12)
    @Synchronized
    fun tile(spec: Spec, dark: Boolean, base: Color, title: Color, caption: Color): Bitmap {
        val key = spec.label + "/" + dark + "/" + base.toArgb() + "/" + title.toArgb() + "/" + caption.toArgb()
        cache.get(key)?.let { return it }
        val data = IntArray(N * N)
        val maxBlack = (safeAlpha(base, title, caption, false) * if(spec.material==SpatialMaterial.Paper) 1f else .55f).toInt()
        val maxWhite = (safeAlpha(base, title, caption, true) * if(spec.material==SpatialMaterial.Paper) 1f else .55f).toInt()
        for (y in 0 until N) for (x in 0 until N) {
            val u = (x + .5) / N
            val v = (y + .5) / N
            val signed = if (spec.material == SpatialMaterial.Paper) paper(u,v,spec,dark) else when (spec.material) {
                SpatialMaterial.Graphite -> .05 * noise(u*44,v*144,144,SEED+9)[0]
                SpatialMaterial.Mineral -> .028 * (noise(u*64,v*64,64,SEED+11)[0] + .3*noise(u*17,v*17,17,SEED+12)[0])
                else -> (when(spec.finish){ "Matte" -> .04; "Glazed" -> .01; else -> .022 }) * 2 * noise(u*96,v*96,96,SEED+13)[0]
            }
            val white = signed >= 0
            val a = (abs(signed)*255).roundToInt().coerceIn(0, if (white) maxWhite else maxBlack)
            val rgb = if (white) 255 else 0
            data[y*N+x] = android.graphics.Color.argb(a,rgb,rgb,rgb)
        }
        return Bitmap.createBitmap(data,N,N,Bitmap.Config.ARGB_8888).also { cache.put(key,it) }
    }
    fun safeAlpha(base: Color, title: Color, caption: Color, white: Boolean): Int {
        val v = if (white) 1f else 0f
        fun ratio(a: Color,b: Color): Float {
            val x=a.luminance(); val y=b.luminance()
            return (max(x,y)+.05f)/(min(x,y)+.05f)
        }
        var safe=0
        for(a in 0..255) {
            val f=a/255f
            val c=Color(base.red*(1-f)+v*f,base.green*(1-f)+v*f,base.blue*(1-f)+v*f)
            if(min(ratio(title,c),ratio(caption,c))<4.55f) break
            safe=a
        }
        return safe
    }
    private fun hash(x: Int, y: Int, seed: Int): Double {
        var n=x*374761393+y*668265263+seed*2246822519L.toInt()
        n=(n xor (n ushr 13))*1274126177
        return ((n xor (n ushr 16)).toLong() and 0xffffffffL)/4294967295.0
    }
    private fun noise(x: Double,y: Double,n: Int,seed: Int): DoubleArray {
        val i=floor(x).toInt(); val j=floor(y).toInt()
        val a=x-i; val b=y-j; val u=a*a*(3-2*a); val v=b*b*(3-2*b)
        fun h(ix:Int,iy:Int)=hash(Math.floorMod(ix,n),Math.floorMod(iy,n),seed)
        val A=h(i,j);val B=h(i+1,j);val C=h(i,j+1);val D=h(i+1,j+1)
        return doubleArrayOf((A+(B-A)*u)*(1-v)+(C+(D-C)*u)*v-.5,
            6*a*(1-a)*((B-A)*(1-v)+(D-C)*v),
            6*b*(1-b)*((C-A)*(1-u)+(D-B)*u))
    }
    private val dFreq=intArrayOf(4,8,16); private val dWeight=doubleArrayOf(.55,.30,.15)
    private val gFreq=intArrayOf(24,48,96,144); private val gWeight=doubleArrayOf(.30,.30,.25,.15)
    private val fFreq=intArrayOf(10,17,29,49,83); private val fWeight=doubleArrayOf(.26,.24,.20,.17,.13)
    private val mats=arrayOf(intArrayOf(1,0,0,1),intArrayOf(1,1,-1,1),intArrayOf(0,1,-1,0),intArrayOf(2,1,-1,2),intArrayOf(1,-1,1,1))
    private val rFreq=intArrayOf(12,24,48); private val rWeight=doubleArrayOf(.45,.33,.22)
    private fun paper(u:Double,v:Double,s:Spec,dark:Boolean):Double {
        var d=0.0;var g=0.0;var gx=0.0;var gy=0.0;var relief=0.0
        for(k in dFreq.indices){val f=dFreq[k];d+=dWeight[k]*noise(u*f,v*f,f,SEED+17+k)[0]}
        for(k in gFreq.indices){val f=gFreq[k];g+=gWeight[k]*noise(u*f,v*f,f,SEED+51+k)[0]}
        for(k in fFreq.indices){val f=fFreq[k];val m=mats[k];val n=noise((m[0]*u+m[1]*v)*f,(m[2]*u+m[3]*v)*f,f,SEED+101+k)
            gx+=fWeight[k]*(m[0]*n[1]+m[2]*n[2]);gy+=fWeight[k]*(m[1]*n[1]+m[3]*n[2])}
        for(k in rFreq.indices){val f=rFreq[k];val n=noise(u*f,v*f,f,SEED+201+k);relief+=rWeight[k]*(-.342*n[1]-.94*n[2])}
        val fiber=min(1.0,hypot(gx,gy))-.28
        val rows=sin(2*PI*32*v+.35*sin(2*PI*4*u))
        return (if(dark) .075 else .058)*(.42*d+1.40*s.grain*g-.77*s.fiber*fiber+.95*s.relief*relief+.24*s.laid*rows)
    }
}

/** Full-quality, always-visible material specimen for the recording catalogue. */
@Composable
internal fun ContinuousMaterialSpecimen(material: String, finish: String) {
    val spec = specimens.firstOrNull { it.material.name == material && it.finish == finish }
    if (spec != null) {
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            ReferenceSpecimen(spec, ReferenceQuality.Full, ReferenceBackdrop.Figma)
        }
    } else Text("Material sem correspondência: " + material + " / " + finish)
}
