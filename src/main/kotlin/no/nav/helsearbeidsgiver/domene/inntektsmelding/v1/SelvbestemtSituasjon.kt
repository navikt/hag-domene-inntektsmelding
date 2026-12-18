package no.nav.helsearbeidsgiver.domene.inntektsmelding.v1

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
    TilbakeEtterPermittering,
}

fun SelvbestemtSituasjon.tekst(): String =
    when (this) {
        SelvbestemtSituasjon.Under16DagerUtenOpptjeningstid -> "Fraværet er under 16 dager og det er ikke fire ukers opptjeningstid"
        SelvbestemtSituasjon.Over16DagerMedEgenmeldingsdager -> "Fraværet er over 16 dager når alle egenmeldingsdagene regnes med"
        SelvbestemtSituasjon.PapirSoeknad -> "Den ansatte har sendt norsk eller utenlandsk søknad om sykepenger på papir"
        SelvbestemtSituasjon.KunBehandlingsdager -> "Arbeidsgiverperioden består kun av behandlingsdager"
        SelvbestemtSituasjon.BehandlingsdagerMedAnnetSykefravaer -> "Arbeidsgiverperioden består av en kombinasjon av behandlingsdager og annet sykefravær"
        SelvbestemtSituasjon.Reisetilskudd -> "Sykmelding med reisetilskudd"
        SelvbestemtSituasjon.UtmeldtAaRegisteret -> "Arbeidsforholdet er avsluttet i Aa-registeret"
        SelvbestemtSituasjon.RapporteresIkkeIAaRegisteret -> "Arbeidsforholdet rapporteres ikke i Aa-registeret"
        SelvbestemtSituasjon.IkkeISaksoversikten -> "Du skal endre innsendt inntektsmelding, men den ligger ikke tilgjengelig i saksoversikten"
        SelvbestemtSituasjon.Kontrollundersoekelse -> "Kontrollundersøkelse som varer mer enn 24 timer"
        SelvbestemtSituasjon.IngenPasser -> "Ingen av situasjonene passer"
        SelvbestemtSituasjon.ArbeidIHelg -> "Arbeid i helg"
        SelvbestemtSituasjon.TilbakeEtterPermittering -> "Tilbake etter permittering"
    }
