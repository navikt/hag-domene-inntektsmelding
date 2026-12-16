package no.nav.helsearbeidsgiver.domene.inntektsmelding.v1

import kotlinx.serialization.Serializable

@Serializable
enum class SelvbestemtSituasjon {
    Under16DagerUtenOpptjeningstid,
    Over16DagerMedEgenmeldingsdager,
    PapirSoeknad,
    KunBehandlingsdager,
    BehandlingsdagerMedAnnetSykefravaer,
    Reisetilskudd,
    UtmeldtAaRegisteret,
    RapporteresIkkeIAaRegisteret,
    IkkeISaksoversikten,
    Kontrollundersoekelse,
    IngenPasser,
    ArbeidIHelg,
    TilbakeEtterPermitering,
}

fun SelvbestemtSituasjon.tekst(): String =
    when (this) {
        SelvbestemtSituasjon.Under16DagerUtenOpptjeningstid -> "Fravær under 16 dager, ikke fire ukers opptjeningstid"
        SelvbestemtSituasjon.Over16DagerMedEgenmeldingsdager -> "Fravær over 16 dager medregnet egenmeldingsdager"
        SelvbestemtSituasjon.PapirSoeknad -> "Søknad om sykepenger på papir"
        SelvbestemtSituasjon.KunBehandlingsdager -> "Arbeidsgiverperioden består kun av behandlingsdager"
        SelvbestemtSituasjon.BehandlingsdagerMedAnnetSykefravaer -> "Arbeidsgiverperioden har behandlingsdager og annet sykefravær"
        SelvbestemtSituasjon.Reisetilskudd -> "Sykmelding med reisetilskudd"
        SelvbestemtSituasjon.UtmeldtAaRegisteret -> "Arbeidsforholdet er avsluttet i Aa-registeret"
        SelvbestemtSituasjon.RapporteresIkkeIAaRegisteret -> "Arbeidsforholdet rapporteres ikke i Aa-registeret"
        SelvbestemtSituasjon.IkkeISaksoversikten -> "Endring av inntektsmelding som ikke ligger i saksoversikten"
        SelvbestemtSituasjon.Kontrollundersoekelse -> "Kontrollundersøkelse som varer mer enn 24 timer"
        SelvbestemtSituasjon.IngenPasser -> "Ingen av situasjonene passet"
        SelvbestemtSituasjon.ArbeidIHelg -> "Arbeid i helg"
        SelvbestemtSituasjon.TilbakeEtterPermitering -> "Tilbake etter permittering"
    }
