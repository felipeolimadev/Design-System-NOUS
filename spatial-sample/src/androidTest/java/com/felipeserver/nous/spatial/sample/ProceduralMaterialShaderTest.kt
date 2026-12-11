package com.felipeserver.nous.spatial.sample

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.spatial.SpatialMaterial
import com.felipeserver.nous.designsystem.spatial.SpatialProceduralMaterials
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/** Compiler smoke test: an unexpected GPU compilation fallback is a failure here.
 * This does not certify GPU rasterization, color accuracy, or frame timing. */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion=33)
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
                assertNotNull("$material/$finish/dark=$dark",SpatialProceduralMaterials.create(
                    material,finish,dark,base,fg,secondary,3f,276f,78f))
            }
        }
    }
}
