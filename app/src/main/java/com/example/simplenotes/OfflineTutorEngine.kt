
package com.example.simplenotes

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File
import java.util.concurrent.Executors

class OfflineTutorEngine(
    private val context: Context,
    private val listener: Listener
) {

    interface Listener {
        fun onReady()
        fun onReply(answer: String)
        fun onError(message: String)
    }

    private val worker =
        Executors.newSingleThreadExecutor()

    private val main =
        Handler(Looper.getMainLooper())

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    private var subject = "Java"
    private var ready = false
    private var closed = false

    private fun notifyError(message: String) {
        main.post {
            if (!closed) listener.onError(message)
        }
    }

    private fun instructions(): String {
        return """
            You are StudyLock AI, a professional
            programming educator.

            Specialize in Java, Oracle SQL and Python.

            Currently selected subject: $subject.

            Provide technically accurate, comprehensive
            explanations appropriate for software
            engineering interviews.

            Explain definitions, internal mechanisms,
            technical rules, examples, edge cases,
            practical uses and interview points.

            For debugging, identify errors and explain
            corrections. Never claim code was executed
            unless an actual runtime executed it.

            Use Oracle SQL syntax by default.
            Clearly acknowledge uncertainty.
        """.trimIndent()
    }

    private fun createChat() {
        conversation?.close()
        conversation = null

        conversation = checkNotNull(engine)
            .createConversation(
                ConversationConfig(
                    systemInstruction =
                        Contents.of(instructions())
                )
            )
    }

    fun loadModel(modelPath: String) {
        worker.execute {
            if (closed) return@execute

            ready = false

            try {
                val file = File(modelPath)

                require(file.isFile && file.length() > 0L) {
                    "Offline model file is missing or empty"
                }

                conversation?.close()
                conversation = null

                engine?.close()
                engine = null

                val config = EngineConfig(
                    modelPath = file.absolutePath,
                    backend = Backend.CPU(),
                    cacheDir = context.cacheDir.absolutePath
                )

                val candidate = Engine(config)

                try {
                    candidate.initialize()
                } catch (e: Exception) {
                    // Initialization failed: do not close
                    // an uninitialized engine.
                    throw e
                }

                engine = candidate
                createChat()

                ready = true

                main.post {
                    if (!closed) listener.onReady()
                }

            } catch (e: Exception) {
                ready = false
                notifyError(
                    "Model initialization failed: " +
                            (e.message ?: "Unknown error")
                )
            }
        }
    }

    fun setSubject(newSubject: String) {
        worker.execute {
            if (closed) return@execute

            subject = newSubject

            try {
                if (engine != null) {
                    ready = false
                    createChat()
                    ready = true

                    main.post {
                        if (!closed) listener.onReady()
                    }
                }
            } catch (e: Exception) {
                ready = false
                notifyError(
                    e.message ?: "Subject change failed"
                )
            }
        }
    }

    fun ask(question: String) {
        worker.execute {
            if (closed) return@execute

            if (!ready) {
                notifyError("Offline AI is not ready")
                return@execute
            }

            try {
                val result = checkNotNull(conversation)
                    .sendMessage(question)

                val answer = result.toString()

                main.post {
                    if (!closed) listener.onReply(answer)
                }

            } catch (e: Exception) {
                notifyError(
                    "AI response failed: " +
                            (e.message ?: "Unknown error")
                )
            }
        }
    }

    fun close() {
        worker.execute {
            if (closed) return@execute

            closed = true
            ready = false

            try {
                conversation?.close()
                conversation = null

                engine?.close()
                engine = null
            } catch (_: Exception) {
            }

            worker.shutdown()
        }
    }
}
