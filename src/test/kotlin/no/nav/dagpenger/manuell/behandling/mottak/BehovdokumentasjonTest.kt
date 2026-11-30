package no.nav.dagpenger.manuell.behandling.mottak

import no.nav.dagpenger.manuell.behandling.avklaring.avklaringerTilBehovRegister
import org.approvaltests.Approvals
import org.approvaltests.core.Options
import org.approvaltests.namer.ApprovalNamer
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Paths

class BehovdokumentasjonTest {
    @Test
    fun `skriv dokumentasjon`() {
        val markdown =
            """
            ># Dokumentasjon på behov for avklaringer
            >
            >Dette er opplysninger som blir innhentet som en del av sjekk på avklaringer. De publiseres som behov på rapiden.
            >
            >|Avklaring|Behov|
            >|---|---|
            ${
                avklaringerTilBehovRegister.toSortedMap().entries.joinToString("\n") { (kode, behov) ->
                    ">|$kode | ${behov.name}|"
                }
            }
            """.trimMargin(">")

        skriv(markdown)
    }

    private companion object {
        val path = "${Paths.get("").toAbsolutePath()}"
        val namer =
            object : ApprovalNamer {
                override fun getApprovedFile(extensionWithDot: String) = fil("approved", extensionWithDot)

                override fun getReceivedFile(extensionWithDot: String) = fil("received", extensionWithDot)

                private fun fil(
                    type: String,
                    extensionWithDot: String,
                ) = File(path, "avklaring-behov.$type.${extensionWithDot.removePrefix(".")}")
            }
        val options = Options().forFile().withExtension(".md")
    }

    private fun skriv(behov: String) {
        Approvals.verify(options.createWriter(behov), namer, options)
    }
}
