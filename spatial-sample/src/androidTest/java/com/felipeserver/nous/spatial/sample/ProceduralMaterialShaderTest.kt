package com.felipeserver.nous.spatial.sample

import androidx.test.ext.junit.runners.AndroidJUnit4
import android.os.Build
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.spatial.SpatialMaterial
import com.felipeserver.nous.designsystem.spatial.SpatialProceduralMaterials
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotSame
import android.os.SystemClock
import android.util.Log
import org.junit.Test
import org.junit.runner.RunWith

/** Compiler smoke test: an unexpected GPU compilation fallback is a failure here.
 * On older APIs verify the unsupported-device fallback instead.
 * This does not certify GPU rasterization, color accuracy, or frame timing. */
@RunWith(AndroidJUnit4::class)
class ProceduralMaterialShaderTest {
    @Test fun compileAllSolidFinishUniforms() {
        val finishes=mapOf(SpatialMaterial.Paper to listOf("Smooth","FineGrain","Fiber","Laid","Pressed"),
            SpatialMaterial.Porcelain to listOf("Matte","Satin","Glazed"),
            SpatialMaterial.Graphite to listOf("Default"),SpatialMaterial.Mineral to listOf("Default"))
        for(dark in listOf(false,true)){
            val p=if(dark)NousDarkPalette else NousLightPalette
            for((material,variants) in finishes)for(finish in variants){
                val base=when(material){SpatialMaterial.Paper->p.canvas;SpatialMaterial.Graphite->NousDarkPalette.surface;
                    SpatialMaterial.Mineral->p.olive;else->p.surface}
                val fg=when(material){SpatialMaterial.Graphite->NousDarkPalette.ink;
                    SpatialMaterial.Mineral->if(dark)p.canvas else p.surface;else->p.ink}
                val secondary=when(material){SpatialMaterial.Graphite->NousDarkPalette.secondary;
                    SpatialMaterial.Mineral->fg;else->p.secondary}
                val result = SpatialProceduralMaterials.create(material,finish,dark,base,fg,secondary,3f,276f,78f)
                val label = "$material/$finish/dark=$dark/API=${Build.VERSION.SDK_INT}"
                if (Build.VERSION.SDK_INT >= 33) assertNotNull(label,result)
                else assertNull("Expected unsupported-device fallback: $label",result)
            }
        }
    }
    @Test fun distinctUniformOwnersAndConstructionCostDiagnostic() {
        val light = NousLightPalette
        val dark = NousDarkPalette
        fun create(d: Boolean, p: com.felipeserver.nous.designsystem.foundation.NousPalette, width: Float): android.graphics.Shader? {
            val start = SystemClock.elapsedRealtimeNanos()
            val result = SpatialProceduralMaterials.create(SpatialMaterial.Porcelain,"Satin",d,
                p.surface,p.ink,p.secondary,3f,width,78f)
            Log.i("NOUS-I02", "constructionNs=${SystemClock.elapsedRealtimeNanos()-start} width=$width dark=$d available=${result!=null}")
            return result
        }
        val a = create(false, light, 276f)
        val b = create(true, dark, 196f)
        val aResized = create(false, light, 252f)
        if (Build.VERSION.SDK_INT >= 33) {
            assertNotNull(a); assertNotNull(b); assertNotNull(aResized)
            assertNotSame(a,b); assertNotSame(a,aResized); assertNotSame(b,aResized)
        } else { assertNull(a); assertNull(b); assertNull(aResized) }
        // Constructor timing only; no claim about GPU draw, driver cache or jank.
    }
    @Test fun rejectUnsupportedMaterialsAndInvalidGeometry() {
        val p = NousLightPalette
        fun create(material: SpatialMaterial, density: Float = 3f,
                   width: Float = 276f, height: Float = 78f) =
            SpatialProceduralMaterials.create(material,"Default",false,
                p.surface,p.ink,p.secondary,density,width,height)
        for (material in listOf(SpatialMaterial.Frost,SpatialMaterial.Optical)) {
            assertNull("Optical material must use its separate renderer: $material",create(material))
        }
        for (invalid in listOf(0f,-1f,Float.NaN,Float.POSITIVE_INFINITY)) {
            assertNull("Invalid density: $invalid",create(SpatialMaterial.Paper,density=invalid))
            assertNull("Invalid width: $invalid",create(SpatialMaterial.Paper,width=invalid))
            assertNull("Invalid height: $invalid",create(SpatialMaterial.Paper,height=invalid))
        }
    }
}
