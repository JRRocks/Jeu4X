package fr.jeu4x.banc

import android.content.Context
import android.opengl.GLES30.*
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Le même plateau rendu en vraie 3D par OpenGL ES 3.0, sans moteur : les modèles low poly du jeu
 * (exportés de Blender par exporter_modeles.py), éclairés par un soleil et une teinte du moment de la journée.
 * Pas d'ombres portées (elles demanderaient une passe de plus).
 */
class Vue3D(ctx: Context, private val plateau: Plateau, private val mesures: Mesures,
            private val modeles: Map<String, FloatArray>, private val continu: Boolean) : GLSurfaceView(ctx) {
    var rendu = ""; private set
    private var etape = 0

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        setRenderer(Rendu())
        renderMode = if (continu) RENDERMODE_CONTINUOUSLY else RENDERMODE_WHEN_DIRTY
        if (!continu) postDelayed(object : Runnable {
            override fun run() { etape++; requestRender(); postDelayed(this, 1000) }
        }, 1000)
    }

    private inner class Rendu : Renderer {
        private var prog = 0
        private val debutModele = HashMap<String, Int>()
        private val nbSommets = HashMap<String, Int>()
        private var vao = 0
        private val proj = FloatArray(16); private val vue = FloatArray(16); private val pv = FloatArray(16)
        private val t0 = System.nanoTime()
        private var l = 1; private var h = 1

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            val debut = System.nanoTime()
            rendu = glGetString(GL_RENDERER) + " / " + glGetString(GL_VERSION)
            prog = programme(
                """#version 300 es
                layout(location=0) in vec3 p; layout(location=1) in vec3 n; layout(location=2) in vec3 c;
                uniform mat4 pv; uniform vec3 decal; uniform vec3 soleil; uniform vec3 teinte;
                out vec3 col;
                void main() { col = c * (0.45 + 0.7 * max(dot(n, soleil), 0.0)) * teinte; gl_Position = pv * vec4(p + decal, 1.0); }""",
                """#version 300 es
                precision mediump float; in vec3 col; out vec4 f;
                void main() { f = vec4(col, 1.0); }""")
            // un seul tampon pour tous les modèles
            var total = 0
            for ((nom, v) in modeles) { debutModele[nom] = total / 9; nbSommets[nom] = v.size / 9; total += v.size }
            val bb = ByteBuffer.allocateDirect(total * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            for (v in modeles.values) bb.put(v)
            bb.position(0)
            val ids = IntArray(1)
            glGenVertexArrays(1, ids, 0); vao = ids[0]; glBindVertexArray(vao)
            glGenBuffers(1, ids, 0); glBindBuffer(GL_ARRAY_BUFFER, ids[0])
            glBufferData(GL_ARRAY_BUFFER, total * 4, bb, GL_STATIC_DRAW)
            for (k in 0..2) { glEnableVertexAttribArray(k); glVertexAttribPointer(k, 3, GL_FLOAT, false, 36, k * 12) }
            glEnable(GL_DEPTH_TEST)
            glFinish()
            mesures.chargementMs = (System.nanoTime() - debut) / 1e6
        }

        override fun onSurfaceChanged(gl: GL10?, w: Int, hh: Int) { glViewport(0, 0, w, hh); l = w; h = hh }

        override fun onDrawFrame(gl: GL10?) {
            val debut = System.nanoTime()
            val t = if (continu) (debut - t0) / 1e9 else etape.toDouble()
            glClearColor(24 / 255f, 28 / 255f, 36 / 255f, 1f)
            glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
            // même cadrage que les images : environ 8 cases dans la largeur de l'écran
            val demiL = 8f * sqrt(2f) / 2f; val demiH = demiL * h / l
            Matrix.orthoM(proj, 0, -demiL, demiL, -demiH, demiH, 1f, 100f)
            val n = plateau.n
            val cx = n / 2f + (sin(t * 0.7) * 2).toFloat(); val cy = -n / 2f + (sin(t * 0.5) * 2).toFloat()
            // caméra de Blender (lib.CAM_ROT) : inclinée de 60°, tournée de 45°
            Matrix.setLookAtM(vue, 0, cx + 0.612f * 30, cy - 0.612f * 30, 0.5f * 30, cx, cy, 0f, -0.354f, 0.354f, 0.866f)
            Matrix.multiplyMM(pv, 0, proj, 0, vue, 0)
            glUseProgram(prog)
            glUniformMatrix4fv(glGetUniformLocation(prog, "pv"), 1, false, pv, 0)
            val s = floatArrayOf(-0.35f, -1f, 1.55f); val ns = sqrt(s[0] * s[0] + s[1] * s[1] + s[2] * s[2])
            glUniform3f(glGetUniformLocation(prog, "soleil"), s[0] / ns, s[1] / ns, s[2] / ns)
            val k = ((sin(t * 0.4) + 1) / 2).toFloat()
            glUniform3f(glGetUniformLocation(prog, "teinte"), 0.55f + 0.45f * k, 0.6f + 0.4f * k, 0.85f + 0.15f * k)
            val decal = glGetUniformLocation(prog, "decal")
            glBindVertexArray(vao)
            for (i in 0 until n) for (j in 0 until n) {
                glUniform3f(decal, i.toFloat(), -j.toFloat(), 0f)
                dessiner(plateau.terrain[i * n + j])
                plateau.objet[i * n + j]?.let { dessiner(it) }
            }
            glFinish()   // pour mesurer le coût réel de l'image, carte graphique comprise
            mesures.image((System.nanoTime() - debut) / 1e6)
        }

        private fun dessiner(nom: String) {
            val d = debutModele[nom] ?: return
            glDrawArrays(GL_TRIANGLES, d, nbSommets.getValue(nom))
        }

        private fun programme(vs: String, fs: String): Int {
            fun shader(type: Int, src: String) = glCreateShader(type).also {
                glShaderSource(it, src); glCompileShader(it)
                val ok = IntArray(1); glGetShaderiv(it, GL_COMPILE_STATUS, ok, 0)
                check(ok[0] != 0) { glGetShaderInfoLog(it) }
            }
            return glCreateProgram().also {
                glAttachShader(it, shader(GL_VERTEX_SHADER, vs)); glAttachShader(it, shader(GL_FRAGMENT_SHADER, fs))
                glLinkProgram(it)
            }
        }
    }

    companion object {
        /** Lit `modeles.bin` (format décrit dans outils/perf/exporter_modeles.py). */
        fun lireModeles(ctx: Context): Map<String, FloatArray> {
            val b = ByteBuffer.wrap(ctx.assets.open("modeles.bin").use { it.readBytes() }).order(ByteOrder.LITTLE_ENDIAN)
            val m = LinkedHashMap<String, FloatArray>()
            repeat(b.int) {
                val nom = ByteArray(b.int).also { b.get(it) }.toString(Charsets.UTF_8)
                val v = FloatArray(b.int * 27); b.asFloatBuffer().get(v); b.position(b.position() + v.size * 4)
                m[nom] = v
            }
            return m
        }
    }
}
