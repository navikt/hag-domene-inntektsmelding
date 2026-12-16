@file:UseSerializers(UuidSerializer::class)

package no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.skjema

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.SelvbestemtSituasjon
import no.nav.helsearbeidsgiver.utils.json.serializer.UuidSerializer
import java.util.UUID

@Serializable
sealed class ArbeidsforholdType {
    abstract val selvbestemtSituasjon: SelvbestemtSituasjon?

    @Serializable
    @SerialName("MedArbeidsforhold")
    data class MedArbeidsforhold(
        val vedtaksperiodeId: UUID,
        override val selvbestemtSituasjon: SelvbestemtSituasjon? = null,
    ) : ArbeidsforholdType()

    @Serializable
    @SerialName("Fisker")
    data class Fisker(
        override val selvbestemtSituasjon: SelvbestemtSituasjon? = null,
    ) : ArbeidsforholdType()

    @Serializable
    @SerialName("UtenArbeidsforhold")
    data class UtenArbeidsforhold(
        override val selvbestemtSituasjon: SelvbestemtSituasjon? = null,
    ) : ArbeidsforholdType()

    @Serializable
    @SerialName("Behandlingsdager")
    data class Behandlingsdager(
        override val selvbestemtSituasjon: SelvbestemtSituasjon? = null,
    ) : ArbeidsforholdType()
}
