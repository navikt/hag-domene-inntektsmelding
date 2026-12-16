package no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.skjema

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.json.jsonObject
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.Arbeidsgiverperiode
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.FlereArbeidsforhold
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.Inntekt
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.Naturalytelse
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.RedusertLoennIAgp
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.Refusjon
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.RefusjonEndring
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.SelvbestemtSituasjon
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.Tariffendring
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.TestData
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.til
import no.nav.helsearbeidsgiver.domene.inntektsmelding.v1.utils.Feilmelding
import no.nav.helsearbeidsgiver.utils.json.fromJson
import no.nav.helsearbeidsgiver.utils.json.toJson
import no.nav.helsearbeidsgiver.utils.test.date.august
import no.nav.helsearbeidsgiver.utils.test.date.juli
import no.nav.helsearbeidsgiver.utils.test.date.juni
import no.nav.helsearbeidsgiver.utils.test.date.mai
import no.nav.helsearbeidsgiver.utils.test.date.oktober
import no.nav.helsearbeidsgiver.utils.test.date.september
import no.nav.helsearbeidsgiver.utils.test.json.removeJsonWhitespace
import no.nav.helsearbeidsgiver.utils.test.wrapper.genererGyldig
import no.nav.helsearbeidsgiver.utils.wrapper.Fnr
import no.nav.helsearbeidsgiver.utils.wrapper.Orgnr
import java.util.UUID

@OptIn(ExperimentalSerializationApi::class)
class SkjemaInntektsmeldingSelvbestemtTest :
    FunSpec({

        context("innebygget validering") {
            context(SkjemaInntektsmeldingSelvbestemt::sykmeldtFnr.name) {
                test("ugyldig") {
                    val skjemaJson =
                        fulltSkjema()
                            .toJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                            .jsonObject
                            .plus(
                                SkjemaInntektsmeldingSelvbestemt::sykmeldtFnr.name to "123".toJson(),
                            ).toJson()

                    shouldThrowExactly<IllegalArgumentException> {
                        skjemaJson.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                    }
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::avsender.name) {
                test("ugyldig orgnr") {
                    val skjema = fulltSkjema()

                    val avsenderJson =
                        skjema.avsender
                            .toJson(SkjemaAvsender.serializer())
                            .jsonObject
                            .plus(
                                SkjemaAvsender::orgnr.name to "0".toJson(),
                            ).toJson()

                    val skjemaJson =
                        skjema
                            .toJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                            .jsonObject
                            .plus(
                                SkjemaInntektsmeldingSelvbestemt::avsender.name to avsenderJson,
                            ).toJson()

                    shouldThrowExactly<IllegalArgumentException> {
                        skjemaJson.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                    }
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::inntekt.name) {
                test("inntekt kan _ikke_ være 'null'") {
                    val skjemaJson =
                        fulltSkjema()
                            .toJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                            .jsonObject
                            .minus(SkjemaInntektsmeldingSelvbestemt::inntekt.name)
                            .toJson()

                    shouldThrowExactly<MissingFieldException> {
                        skjemaJson.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                    }
                }
            }
        }

        context(SkjemaInntektsmeldingSelvbestemt::valider.name) {

            test("skjema uten feil valideres uten feilmeldinger") {
                fulltSkjema().valider().shouldBeEmpty()
            }

            context(SkjemaInntektsmeldingSelvbestemt::avsender.name) {
                test("ugyldig tlf") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                avsender =
                                    it.avsender.copy(
                                        tlf = "hæ?",
                                    ),
                            )
                        }

                    skjema.valider() shouldBe setOf(Feilmelding.TLF)
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::sykmeldingsperioder.name) {
                test("ugyldig tom liste") {
                    val skjema =
                        fulltSkjema().copy(
                            sykmeldingsperioder = emptyList(),
                        )

                    skjema.valider() shouldBe setOf(Feilmelding.SYKEMELDINGER_IKKE_TOM)
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::agp.name) {
                test("AGP kan være 'null'") {
                    val skjema = fulltSkjema().copy(agp = null)

                    skjema.valider().shouldBeEmpty()
                }

                test("AGP kan _ikke_ være tom når AG betaler full lønn i AGP") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                agp =
                                    it.agp?.copy(
                                        perioder = emptyList(),
                                        redusertLoennIAgp = null,
                                    ),
                            )
                        }

                    skjema.valider() shouldBe setOf(Feilmelding.AGP_UNDER_16_KREVER_REDUSERT_LOENN_ELLER_BEHANDLINGSDAGER)
                }

                test("AGP kan være tom når AG _ikke_ betaler full lønn i AGP") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                agp =
                                    it.agp?.copy(
                                        perioder = emptyList(),
                                        redusertLoennIAgp =
                                            RedusertLoennIAgp(
                                                beloep = 22000.0,
                                                begrunnelse = RedusertLoennIAgp.Begrunnelse.FiskerMedHyre,
                                            ),
                                    ),
                            )
                        }

                    skjema.valider().shouldBeEmpty()
                }

                test("AGP kan være maks 16 dager") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                agp =
                                    it.agp?.copy(
                                        perioder =
                                            listOf(
                                                8.august til 17.august,
                                                20.august til 31.august,
                                            ),
                                    ),
                                refusjon = null,
                            )
                        }

                    skjema.valider() shouldBe setOf(Feilmelding.AGP_MAKS_16)
                }

                test("AGP kan være 12 dager når arbeidsforholdType er Behandlingsdager") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                arbeidsforholdType = ArbeidsforholdType.Behandlingsdager(),
                                agp =
                                    it.agp?.copy(
                                        perioder =
                                            listOf(
                                                8.august til 8.august,
                                                15.august til 15.august,
                                                22.august til 22.august,
                                                29.august til 29.august,
                                                5.september til 5.september,
                                                12.september til 12.september,
                                                19.september til 19.september,
                                                26.september til 26.september,
                                                3.oktober til 3.oktober,
                                                10.oktober til 10.oktober,
                                                17.oktober til 17.oktober,
                                                24.oktober til 24.oktober,
                                            ),
                                    ),
                                refusjon = null,
                            )
                        }

                    skjema.valider().shouldBeEmpty()
                }

                test("AGP kan inneholde egenmeldinger som kommer etter gjenopptatt arbeid") {
                    val skjemaMedGyldigeEgenmenldinger =
                        fulltSkjema().copy(
                            sykmeldingsperioder =
                                listOf(
                                    1.juni til 12.juni,
                                    19.juni til 30.juni,
                                ),
                            agp =
                                Arbeidsgiverperiode(
                                    perioder =
                                        listOf(
                                            1.juni til 12.juni,
                                            14.juni til 15.juni, // egenmelding er gyldig pga. gjenopptatt arbeid 13.
                                            19.juni til 20.juni,
                                        ),
                                    redusertLoennIAgp = null,
                                ),
                        )

                    skjemaMedGyldigeEgenmenldinger.valider().shouldBeEmpty()
                }

                test("AGP kan _ikke_ inneholde egenmeldinger som kommer rett etter sykmelding") {
                    val skjemaMedUgyldigeEgenmenldinger =
                        fulltSkjema().copy(
                            sykmeldingsperioder =
                                listOf(
                                    5.juni til 12.juni,
                                    19.juni til 30.juni,
                                ),
                            agp =
                                Arbeidsgiverperiode(
                                    perioder =
                                        listOf(
                                            4.juni til 14.juni, // egenmelding 13.-14. er ikke gyldig ettersom arbeid ikke er gjenopptatt før 13.
                                            19.juni til 23.juni,
                                        ),
                                    redusertLoennIAgp = null,
                                ),
                        )

                    skjemaMedUgyldigeEgenmenldinger.valider() shouldBe setOf(Feilmelding.AGP_EGENMELDING_ETTER_GJENOPPTATT_ARBEID)
                }

                context(Arbeidsgiverperiode::redusertLoennIAgp.name) {
                    test("'redusertLoennIAgp' kan være 'null'") {
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    agp =
                                        it.agp?.copy(
                                            redusertLoennIAgp = null,
                                        ),
                                )
                            }

                        skjema.valider().shouldBeEmpty()
                    }

                    testBeloep { beloep, forventetFeil ->
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    agp =
                                        it.agp?.copy(
                                            redusertLoennIAgp =
                                                RedusertLoennIAgp(
                                                    beloep = beloep,
                                                    begrunnelse = RedusertLoennIAgp.Begrunnelse.Saerregler,
                                                ),
                                        ),
                                )
                            }

                        skjema.valider() shouldContainAll forventetFeil
                    }
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::inntekt.name) {

                context(Inntekt::beloep.name) {
                    testBeloep { beloep, forventetFeil ->
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    inntekt =
                                        it.inntekt.copy(
                                            beloep = beloep,
                                        ),
                                )
                            }

                        skjema.valider() shouldContainAll forventetFeil
                    }
                }

                test("'endringAarsaker' kan være tom") {
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                inntekt =
                                    it.inntekt.copy(
                                        endringAarsaker = emptyList(),
                                    ),
                            )
                        }

                    skjema.valider().shouldBeEmpty()
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::naturalytelser.name) {
                test("'naturalytelser' kan være tom") {
                    val skjema =
                        fulltSkjema().copy(
                            naturalytelser = emptyList(),
                        )

                    skjema.valider().shouldBeEmpty()
                }

                withData(
                    nameFn = { (beloep, forventetFeil) ->
                        "beløp $beloep gir ${forventetFeil.size} feil"
                    },
                    1.0 to emptySet(),
                    0.0 to setOf(Feilmelding.KREVER_BELOEP_STOERRE_ENN_NULL),
                    -1.0 to setOf(Feilmelding.KREVER_BELOEP_STOERRE_ENN_NULL),
                    1_000_000.0 to setOf(Feilmelding.KREVER_BELOEP_STOERRE_ENN_NULL),
                ) { (beloep, forventetFeil) ->
                    val skjema =
                        fulltSkjema().copy(
                            naturalytelser =
                                listOf(
                                    Naturalytelse(
                                        naturalytelse = Naturalytelse.Kode.BIL,
                                        verdiBeloep = beloep,
                                        sluttdato = 20.juni,
                                    ),
                                ),
                        )

                    skjema.valider() shouldContainAll forventetFeil
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::refusjon.name) {
                test("refusjon kan være 'null'") {
                    val skjema = fulltSkjema().copy(refusjon = null)

                    skjema.valider().shouldBeEmpty()
                }

                context(Refusjon::beloepPerMaaned.name) {
                    testBeloep { beloep, forventetFeil ->
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    refusjon =
                                        it.refusjon?.copy(
                                            beloepPerMaaned = beloep,
                                        ),
                                )
                            }

                        skjema.valider() shouldContainAll forventetFeil
                    }
                }

                context(Refusjon::endringer.name) {
                    test("'endringer' kan være tom") {
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    refusjon =
                                        it.refusjon?.copy(
                                            endringer = emptyList(),
                                        ),
                                )
                            }

                        skjema.valider().shouldBeEmpty()
                    }

                    testBeloep { beloep, forventetFeil ->
                        val skjema =
                            fulltSkjema().let {
                                it.copy(
                                    refusjon =
                                        it.refusjon?.copy(
                                            endringer =
                                                listOf(
                                                    RefusjonEndring(
                                                        beloep = beloep,
                                                        startdato = 21.juni,
                                                    ),
                                                ),
                                        ),
                                )
                            }

                        skjema.valider() shouldContainAll forventetFeil
                    }
                }
            }

            context(SkjemaInntektsmeldingSelvbestemt::flereArbeidsforhold.name) {
                test("gyldig får _ikke_ valideringsfeil") {
                    val gyldig =
                        fulltSkjema().copy(
                            flereArbeidsforhold = TestData.flereArbeidsforhold,
                        )

                    gyldig.valider().shouldBeEmpty()
                }

                test("_ikke_ gyldig får valideringsfeil") {
                    val ugyldig =
                        fulltSkjema().copy(
                            flereArbeidsforhold =
                                FlereArbeidsforhold(
                                    harLikLoenn = true,
                                    erSykmeldtFraAlle = true,
                                    arbeidsforhold = emptyList(),
                                ),
                        )

                    ugyldig.valider().shouldNotBeEmpty()
                }

                test("Sum av inntektene fra flere arbeidsforhold kan ikke være forskjellig fra rapportert inntekt") {
                    // suminntekt av alle arbeidsforhold er 50_000.0
                    val skjema =
                        fulltSkjema().let {
                            it.copy(
                                inntekt = it.inntekt.copy(beloep = 49_000.0),
                                flereArbeidsforhold = TestData.flereArbeidsforholdMedUgyldigInntekt,
                            )
                        }

                    skjema.valider() shouldContainExactly setOf(Feilmelding.FLERE_ARBEIDSFORHOLD_INNTEKT_SUM_IKKE_AVVIK)
                }

                context("flere arbeidsforhold uten arbeidsforholdstype 'med arbeidsforhold' er _ikke_ gyldig") {
                    withData(
                        nameFn = { "${it::class.simpleName}" },
                        ArbeidsforholdType.Behandlingsdager(),
                        ArbeidsforholdType.Fisker(),
                        ArbeidsforholdType.UtenArbeidsforhold(),
                    ) {
                        val skjema =
                            fulltSkjema().copy(
                                arbeidsforholdType = it,
                                flereArbeidsforhold = TestData.flereArbeidsforhold,
                            )

                        skjema.valider() shouldContainExactly setOf(Feilmelding.TEKNISK_FEIL)
                    }
                }
            }

            test("bestemmende fraværsdag før inntektsdato") {
                val skjema =
                    fulltSkjema().let {
                        it.copy(
                            agp =
                                it.agp?.copy(
                                    perioder =
                                        listOf(
                                            6.juni til 21.juni,
                                        ),
                                ),
                            inntekt =
                                it.inntekt.copy(
                                    inntektsdato = 7.juni,
                                ),
                        )
                    }

                skjema.valider() shouldBe setOf(Feilmelding.TEKNISK_FEIL)
            }

            test("refusjonsbeløp over inntekt") {
                val skjema =
                    fulltSkjema().let {
                        it.copy(
                            inntekt =
                                it.inntekt.copy(
                                    beloep = 15000.0,
                                ),
                            refusjon =
                                it.refusjon?.copy(
                                    beloepPerMaaned = 15001.0,
                                ),
                        )
                    }

                skjema.valider() shouldBe setOf(Feilmelding.REFUSJON_IKKE_OVER_INNTEKT)
            }

            test("refusjonsbeløp i endring over inntekt") {
                val skjema =
                    fulltSkjema().let {
                        it.copy(
                            inntekt =
                                it.inntekt.copy(
                                    beloep = 8000.0,
                                ),
                            refusjon =
                                it.refusjon?.copy(
                                    endringer =
                                        listOf(
                                            RefusjonEndring(
                                                beloep = 8000.1,
                                                startdato = 19.juni,
                                            ),
                                        ),
                                ),
                        )
                    }

                skjema.valider() shouldBe setOf(Feilmelding.REFUSJON_IKKE_OVER_INNTEKT)
            }

            test("duplikate feilmeldinger fjernes") {
                val skjema =
                    fulltSkjema().let {
                        it.copy(
                            agp =
                                it.agp?.copy(
                                    redusertLoennIAgp =
                                        it.agp.redusertLoennIAgp?.copy(
                                            beloep = -11.0,
                                        ),
                                ),
                            refusjon =
                                it.refusjon?.copy(
                                    beloepPerMaaned = -22.0,
                                ),
                        )
                    }

                skjema.valider() shouldBe setOf(Feilmelding.KREVER_BELOEP_STOERRE_ELLER_LIK_NULL)
            }

            test("ulike feilmeldinger bevares") {
                val skjema =
                    fulltSkjema().let {
                        it.copy(
                            avsender =
                                it.avsender.copy(
                                    tlf = "112",
                                ),
                            sykmeldingsperioder = emptyList(),
                            refusjon =
                                it.refusjon?.copy(
                                    beloepPerMaaned = -17.0,
                                ),
                        )
                    }

                skjema.valider() shouldBe
                    setOf(
                        Feilmelding.TLF,
                        Feilmelding.SYKEMELDINGER_IKKE_TOM,
                        Feilmelding.KREVER_BELOEP_STOERRE_ELLER_LIK_NULL,
                    )
            }
        }

        context("serialisering") {
            context(SkjemaInntektsmeldingSelvbestemt::arbeidsforholdType.name) {
                val vedtaksperiodeId = UUID.randomUUID()
                withData(
                    nameFn = { "${it::class.simpleName}" },
                    ArbeidsforholdType.MedArbeidsforhold(vedtaksperiodeId),
                    ArbeidsforholdType.Behandlingsdager(),
                    ArbeidsforholdType.Fisker(),
                    ArbeidsforholdType.UtenArbeidsforhold(),
                ) { arbeidsforholdType ->
                    val skjema = fulltSkjema().copy(arbeidsforholdType = arbeidsforholdType)
                    skjema.arbeidsforholdType shouldBe arbeidsforholdType

                    val json = skjema.toJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                    val deserialisertSkjema = json.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())

                    deserialisertSkjema.arbeidsforholdType shouldBe arbeidsforholdType
                }
            }

            test(SkjemaInntektsmeldingSelvbestemt::flereArbeidsforhold.name) {
                val faisuSkjema = fulltSkjema().copy(flereArbeidsforhold = TestData.flereArbeidsforhold)
                val hardcodedJson =
                    """
                    {
                        "harLikLoenn": false,
                        "erSykmeldtFraAlle": false,
                        "arbeidsforhold": [
                            {
                                "inkludertISykefravaer": true,
                                "yrkesbeskrivelse": "Snekker",
                                "stillingsprosent": 40.0,
                                "inntekt": 20000.0
                            },
                            {
                                "inkludertISykefravaer": false,
                                "yrkesbeskrivelse": "Stuntmann",
                                "stillingsprosent": 40.0,
                                "inntekt": 30000.0
                            }
                        ]
                    }
                    """.removeJsonWhitespace()

                val json = faisuSkjema.toJson(SkjemaInntektsmeldingSelvbestemt.serializer()).toString()
                json shouldContain hardcodedJson

                val im = json.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                im.flereArbeidsforhold shouldBe TestData.flereArbeidsforhold
            }

            test("${SkjemaInntektsmeldingSelvbestemt::arbeidsforholdType.name} med ${ArbeidsforholdType::selvbestemtSituasjon.name}") {
                val arbeidsforholdType = ArbeidsforholdType.Fisker(SelvbestemtSituasjon.PapirSoeknad)
                val skjema = fulltSkjema().copy(arbeidsforholdType = arbeidsforholdType)

                val json = skjema.toJson(SkjemaInntektsmeldingSelvbestemt.serializer()).toString()
                json shouldContain "\"arbeidsforholdType\":{\"type\":\"Fisker\",\"selvbestemtSituasjon\":\"PapirSoeknad\"}"

                val im = json.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                im.arbeidsforholdType shouldBe arbeidsforholdType
            }

            test("${SkjemaInntektsmeldingSelvbestemt::arbeidsforholdType.name} uten ${ArbeidsforholdType::selvbestemtSituasjon.name} i gammel JSON") {
                val skjema = fulltSkjema().copy(arbeidsforholdType = ArbeidsforholdType.Fisker())

                val json = skjema.toJson(SkjemaInntektsmeldingSelvbestemt.serializer()).toString()
                json shouldContain "\"arbeidsforholdType\":{\"type\":\"Fisker\"}"

                val im = json.fromJson(SkjemaInntektsmeldingSelvbestemt.serializer())
                im.arbeidsforholdType.selvbestemtSituasjon shouldBe null
            }
        }
    })

private fun fulltSkjema(): SkjemaInntektsmeldingSelvbestemt =
    SkjemaInntektsmeldingSelvbestemt(
        selvbestemtId = UUID.randomUUID(),
        arbeidsforholdType = ArbeidsforholdType.MedArbeidsforhold(UUID.randomUUID()),
        sykmeldtFnr = Fnr.genererGyldig(),
        avsender =
            SkjemaAvsender(
                orgnr = Orgnr.genererGyldig(),
                tlf = "45456060",
            ),
        sykmeldingsperioder =
            listOf(
                5.juni til 20.juni,
                21.juni til 30.juni,
                6.juli til 25.juli,
            ),
        agp =
            Arbeidsgiverperiode(
                perioder =
                    listOf(
                        2.juni til 2.juni,
                        4.juni til 18.juni,
                    ),
                redusertLoennIAgp =
                    RedusertLoennIAgp(
                        beloep = 34_000.0,
                        begrunnelse = RedusertLoennIAgp.Begrunnelse.LovligFravaer,
                    ),
            ),
        inntekt =
            Inntekt(
                beloep = 50_000.0,
                inntektsdato = 31.mai,
                endringAarsaker =
                    listOf(
                        Tariffendring(
                            gjelderFra = 30.juni,
                            bleKjent = 5.juli,
                        ),
                    ),
            ),
        naturalytelser =
            listOf(
                Naturalytelse(
                    naturalytelse = Naturalytelse.Kode.OPSJONER,
                    verdiBeloep = 4000.0,
                    sluttdato = 15.juni,
                ),
                Naturalytelse(
                    naturalytelse = Naturalytelse.Kode.ELEKTRONISKKOMMUNIKASJON,
                    verdiBeloep = 555.0,
                    sluttdato = 25.juni,
                ),
            ),
        refusjon =
            Refusjon(
                beloepPerMaaned = 10_000.0,
                endringer =
                    listOf(
                        RefusjonEndring(
                            beloep = 8000.0,
                            startdato = 10.juli,
                        ),
                        RefusjonEndring(
                            beloep = 6000.0,
                            startdato = 20.juli,
                        ),
                        RefusjonEndring(
                            beloep = 0.0,
                            startdato = 30.juli,
                        ),
                    ),
            ),
        flereArbeidsforhold = null,
    )
