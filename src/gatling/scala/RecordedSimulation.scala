import io.gatling.core.Predef._
import io.gatling.core.check.CheckBuilder
import io.gatling.core.check.css.CssCheckType
import io.gatling.http.Predef._
import jodd.lagarto.dom.NodeSelector

class RecordedSimulation extends Simulation {

  private val httpProtocol = http
    .baseUrl("https://probate.perftest.platform.hmcts.net")
    .inferHtmlResources()
    .silentResources

  val probateHeader = Map(
    "accept" -> "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9",
    "accept-encoding" -> "gzip, deflate, br",
    "accept-language" -> "en-GB,en;q=0.9",
    "sec-fetch-dest" -> "document",
    "sec-fetch-mode" -> "navigate",
    "sec-fetch-site" -> "same-origin",
    "sec-fetch-user" -> "?1",
    "upgrade-insecure-requests" -> "1"
  )

  private val idamUrl = "https://idam-web-public.perftest.platform.hmcts.net"

  private val paymentsUrl = "https://card.payments.service.gov.uk"

  def csrfCheck: CheckBuilder[CssCheckType, NodeSelector] = css("input[name='_csrf']", "value").saveAs("csrf")

  val userFeeder = csv("users.csv").circular
  val postcodeFeeder = csv("postcodes.csv").random

  private val scn = scenario("ProbateSimulation")
    .exitBlockOnFail(
      feed(userFeeder)
      .group("Probate_001_HomePage") {

        exec(http("Probate_001_005_HomePage")
          .get("/")
          .headers(probateHeader)
          .header("sec-fetch-site", "none")
          .check(regex("state=([a-z0-9-]+)&client").saveAs("state"))
          .check(csrfCheck)
          .check(substring("Sign in or create an account")))

      }

      .pause(1)

      .group ("Probate_000_Login") {
        exec(http("Login")
          .post(idamUrl + "/login?ui_locales=en&response_type=code&state=#{state}&client_id=probate&redirect_uri=https://probate.perftest.platform.hmcts.net/oauth2/callback")
          .headers(probateHeader)
          .formParam("username", "#{user}")
          .formParam("password", "#{password}")
          .formParam("save", "Sign in")
          .formParam("selfRegistrationEnabled", "true")
          .formParam("_csrf", "#{csrf}")
          .check(regex("Apply for probate|Probate applications")))
      }

      .pause(1)

      .group("Probate_010_StartEligibility") {

        exec(http("StartEligibility")
          .get("/death-certificate")
          .check(csrfCheck)
          .check(substring("Do you have the death certificate")))

      }

      .pause(1)

      .group("Probate_020_DeathCertificateSubmit") {

        exec(http("DeathCertificateSubmit")
          .post("/death-certificate")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("deathCertificate", "optionYes")
          .check(csrfCheck)
          .check(substring("Is the original death certificate in English")))

      }

      .pause(1)

      .group("Probate_025_DeathCertEnglishSubmit") {

        exec(http("DeathCertEnglishSubmit")
          .post("/death-certificate-english")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("deathCertificateInEnglish", "optionYes")
          .check(csrfCheck)
          .check(substring("Did the person who died live permanently")))

      }

      .pause(1)

      .group("Probate_030_DomicileSubmit") {

        exec(http("DomicileSubmit")
          .post("/deceased-domicile")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("domicile", "optionYes")
          .check(csrfCheck)
          .check(substring("1 January 2022")))

      }

      .pause(1)

      .group("Probate_035_ExceptedEstatesDodSubmit") {

        exec(http("EEDodSubmit")
          .post("/ee-deceased-dod")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("eeDeceasedDod", "optionYes")
          .check(csrfCheck)
          .check(substring("Have you worked out")))

      }

      .pause(1)

      .group("Probate_040_ExceptedEstatesValuedSubmit") {

        exec(http("ExceptedEstatesValuedSubmit")
          .post("/ee-estate-valued")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("eeEstateValued", "optionYes")
          .check(csrfCheck)
          .check(substring("Did the person who died leave a will")))

      }

      .pause(1)

      .group("Probate_050_WillLeftSubmit") {

        exec(http("WillLeftSubmit")
          .post("/will-left")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("left", "optionYes")
          .check(csrfCheck)
          .check(substring("Do you have the original will")))

      }

      .pause(1)

      .group("Probate_060_WillOriginalSubmit") {

        exec(http("WillOriginalSubmit")
          .post("/will-original")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("original", "optionYes")
          .check(csrfCheck)
          .check(substring("Are you named as an executor")))

      }

      .pause(1)

      .group("Probate_070_NamedExecutorSubmit") {

        exec(http("NamedExecutorSubmit")
          .post("/applicant-executor")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("executor", "optionYes")
          .check(csrfCheck)
          .check(substring("Are all the executors able to make their own decisions")))

      }

      .pause(1)

      .group("Probate_080_MentalCapacitySubmit") {

        exec(http("MentalCapacitySubmit")
          .post("/mental-capacity")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("mentalCapacity", "optionYes")
          .check(substring("Complete these steps")))

      }

      .pause(1)

      .group ("Probate_100_SectionOneStart") {

        exec(http("SectionOneStart")
          .get("/bilingual-gop")
          .headers(probateHeader)
          .check(csrfCheck)
          .check(substring("Do you require a bilingual grant")))

      }

      .pause(1)

      .group("Probate_110_BilingualGrantSubmit") {

        exec(http("BilingualGrantSubmit")
          .post("/bilingual-gop")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("bilingual", "optionNo")
          .check(csrfCheck)
          .check(substring("full name of the person who died")))

      }

      .pause(1)

      .group("Probate_120_DeceasedNameSubmit") {

        exec(http("DeceasedNameSubmit")
          .post("/deceased-name")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("firstName", "Perf")
          .formParam("lastName", "Test")
          .check(csrfCheck)
          .check(substring("exactly how the name is written on the will")))

      }

      .pause(1)

      .group("Probate_125_NameAsOnWillSubmit") {

        exec(http("NameAsOnWillSubmit")
          .post("/deceased-name-as-on-will")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("nameAsOnTheWill", "optionYes")
          .check(csrfCheck)
          .check(substring("What was their date of birth")))

      }

      .pause(1)

      .group("Probate_130_DeceasedDOBSubmit") {

        exec(http("DeceasedDOBSubmit")
          .post("/deceased-dob")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("dob-day", "01")
          .formParam("dob-month", "02")
          .formParam("dob-year", "1950")
          .check(csrfCheck)
          .check(substring("What was the date that they died")))

      }

      .pause(1)

      .group("Probate_140_DeceasedDODSubmit") {

        exec(http("DeceasedDODSubmit")
          .post("/deceased-dod")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("dod-day", "03")
          .formParam("dod-month", "04")
          .formParam("dod-year", "2025")
          .check(csrfCheck)
          .check(substring("permanent address at the time of their death")))

      }

      .pause(1)

      .group("Probate_145_PostcodeLookup") {

        feed(postcodeFeeder)

        .exec(http("PostcodeLookup")
          .post("/find-address")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("postcode", "#{postcode}")
          .formParam("referrer", "DeceasedAddress")
          .formParam("addressFound", "none")
          .check(csrfCheck)
          .check(regex("""value="0" >(.*)<\/option>""").transform(x => x.split(", ")).saveAs("addressLines")))

      }

      .pause(1)

      .group("Probate_150_DeceasedAddressSubmit") {

        exec(http("DeceasedAddressSubmit")
          .post("/deceased-address")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("addressLine1", "{#addressLines(0)}")
          .formParam("addressLine2", "")
          .formParam("addressLine3", "")
          .formParam("postTown", "{#addressLines(1)}")
          .formParam("newPostCode", "#{postcode}")
          .formParam("country", "")
          .check(csrfCheck)
          .check(substring("die in England or Wales")))

      }

      .pause(1)

      .group("Probate_160_DiedEngOrWalesSubmit") {

        exec(http("DiedEngOrWalesSubmit")
          .post("/died-eng-or-wales")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("diedEngOrWales", "optionYes")
          .check(csrfCheck)
          .check(substring("Do you have a death certificate")))

      }

      .pause(1)

      .group("Probate_170_CertificateInterimSubmit") {

        exec(http("CertificateInterimSubmit")
          .post("/certificate-interim")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("deathCertificate", "optionDeathCertificate")
          .check(csrfCheck)
          .check(substring("report the estate value to HMRC")))

      }

      .pause(1)

      .group("Probate_172_CalcCheckSubmit") {

        exec(http("CalcCheckSubmit")
          .post("/calc-check")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("calcCheckCompleted", "optionYes")
          .check(csrfCheck)
          .check(substring("Which forms did you submit to HMRC")))

      }

      .pause(1)

      .group("Probate_175_HMRCFormsSubmit") {

        exec(http("HMRCFormsSubmit")
          .post("/new-submitted-to-hmrc")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("ihtFormEstateId", "optionIHT400")
          .check(csrfCheck)
          .check(substring("Have you received a letter from HMRC")))

      }

      .pause(1)

      .group("Probate_180_HMRCLetterSubmit") {

        exec(http("HMRCLetterSubmit")
          .post("/hmrc-letter")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("hmrcLetterId", "optionYes")
          .check(csrfCheck)
          .check(substring("Enter the unique probate code")))

      }

      .pause(1)

      .group("Probate_185_HMRCCodeSubmit") {

        exec(http("HMRCCodeSubmit")
          .post("/unique-probate-code")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("uniqueProbateCodeId", "CTS 040523 1104 3tpp s8e9")
          .check(csrfCheck)
          .check(substring("What are the values of assets")))

      }

      .pause(1)

      .group("Probate_190_EstateValuesSubmit") {

        exec(http("EstateValuesSubmit")
          .post("/probate-estate-values")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("grossValueField", "900000")
          .formParam("netValueField", "800000")
          .check(csrfCheck)
          .check(substring("have assets in another name")))

      }

      .pause(1)

      .group("Probate_200_DeceasedAliasSubmit") {

        exec(http("DeceasedAliasSubmit")
          .post("/deceased-alias")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("alias", "optionNo")
          .check(csrfCheck)
          .check(substring("get married or form a civil partnership")))

      }

      .pause(1)

      .group("Probate_210_DeceasedMarriedSubmit") {

        exec(http("DeceasedMarriedSubmit")
          .post("/deceased-married")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("married", "optionNo")
          .check(csrfCheck)
          .check(substring("Does the will have any damage or marks")))

      }

      .pause(1)

      .group("Probate_215_WillDamagesSubmit") {

        exec(http("WillDamagesSubmit")
          .post("/will-has-damage")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("otherDamageDescription", "")
          .formParam("willHasVisibleDamage", "optionNo")
          .check(csrfCheck)
          .check(substring("Were any codicils made to the will")))

      }

      .pause(1)

      .group("Probate_220_WillCodicilsSubmit") {

        exec(http("WillCodicilsSubmit")
          .post("/will-codicils")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("codicils", "optionNo")
          .check(csrfCheck)
          .check(substring("Did the person who died leave any other written wishes")))

      }

      .pause(1)

      .group("Probate_235_CodicilsDamageSubmit") {

        exec(http("CodicilsDamageSubmit")
          .post("/codicils-have-damage")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("otherDamageDescription", "")
          .formParam("codicilsHasVisibleDamage", "optionNo")
          .check(substring("Did the person who died leave any other written wishes")))

      }

      .pause(1)

      .group("Probate_238_WrittenWishesSubmit") {

        exec(http("WrittenWishesSubmit")
          .post("/deceased-written-wishes")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("deceasedWrittenWishes", "optionNo")
          .check(substring("Complete these steps"))
          .check(regex("Tell us about the person who has died(?s).*?govuk-task-list__status\">(.+?)</div>").is("Completed")))

      }

      .pause(1)


    .group ("Probate_240_SectionTwoStart") {

      exec(http("SectionTwoStart")
        .get("/applicant-name")
        .headers(probateHeader)
        .check(csrfCheck)
        .check(substring("What is your full name")))

    }

      .pause(1)

      .group("Probate_250_ApplicantNameSubmit") {

        exec(http("ApplicantNameSubmit")
          .post("/applicant-name")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("firstName", "Perf")
          .formParam("lastName", "Executor")
          .check(csrfCheck)
          .check(substring("exactly how your name is written in the will")))

      }

      .pause(1)

      .group("Probate_260_ApplicantNameAsOnWillSubmit") {

        exec(http("ApplicantNameAsOnWillSubmit")
          .post("/applicant-name-as-on-will")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("nameAsOnTheWill", "optionYes")
          .check(csrfCheck)
          .check(substring("What is your phone number")))

      }

      .pause(1)

      .group("Probate_270_ApplicantPhoneSubmit") {

        exec(http("ApplicantPhoneSubmit")
          .post("/applicant-phone")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("phoneNumber", "07000000000")
          .check(csrfCheck)
          .check(substring("What is your address")))

      }

      .group("Probate_275_PostcodeLookup") {

        feed(postcodeFeeder)

        .exec(http("PostcodeLookup")
          .post("/find-address")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("postcode", "#{postcode}")
          .formParam("referrer", "ApplicantAddress")
          .formParam("addressFound", "none")
          .check(csrfCheck)
          .check(regex("""value="0" >(.*)<\/option>""").transform(x => x.split(", ")).saveAs("addressLines")))

      }

      .pause(1)

      .group("Probate_280_ApplicantAddressSubmit") {

        exec(http("ApplicantAddressSubmit")
          .post("/applicant-address")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("addressLine1", "#{addressLines(0)}")
          .formParam("addressLine2", "")
          .formParam("addressLine3", "")
          .formParam("postTown", "#{addressLines(1)}")
          .formParam("newPostCode", "#{postcode}")
          .formParam("country", "")
          .check(csrfCheck)
          .check(substring("Check the original will now")))

      }

      .pause(1)

      .group("Probate_285_CheckWillExecSubmit") {

        exec(http("CheckWillExecSubmit")
          .post("/check-will-executors")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
          .check(substring("Executors named in the will")))

      }

      .pause(1)

      .group("Probate_290_ExecutorsNamedSubmit") {

        exec(http("ExecutorsNamedSubmit")
          .post("/executors-named")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("executorsNamed", "optionNo")
          .formParam("executorsNamedChecked", "true")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
          .check(regex("Give details about the executors(?s).*?<span class=.govuk-tag task-completed.>Completed</span>|Equality and diversity questions")))

      }

      .group ("Probate_370_SectionThreeStart") {

      exec(http("SectionThreeStart")
        .get("/summary/declaration")
        .headers(probateHeader)
        .check(substring("Check your answers")))

    }

      .pause(1)

      .group("Probate_380_Declaration") {

        exec(http("Declaration")
          .get("/declaration")
          .headers(probateHeader)
          .check(csrfCheck)
          .check(substring("Check the legal statement and make your declaration")))

      }

      .pause(1)

      .group("Probate_390_DeclarationSubmit") {

        exec(http("DeclarationSubmit")
          .post("/declaration")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("declarationCheckbox", "true")
          .check(regex("Check your answers and make your legal declaration(?s).*?govuk-task-list__status\">(.+?)</div>").is("Completed")))

      }

      .group("Probate_460_SectionFourStart") {

        exec(http("SectionFourStart")
          .get("/copies-uk")
          .headers(probateHeader)
          .check(csrfCheck)
          .check(substring("How many extra official copies")))

      }

      .pause(1)

      .group("Probate_470_ExtraCopiesSubmit") {

        exec(http("ExtraCopiesSubmit")
          .post("/copies-uk")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("uk", "1")
          .check(csrfCheck)
          .check(substring("have assets outside the UK")))

      }

      .pause(1)

      .group("Probate_480_AssetsOverseasSubmit") {

        exec(http("AssetsOverseasSubmit")
          .post("/assets-overseas")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .formParam("assetsoverseas", "optionNo")
          .check(substring("Check your answers")))

      }

      .group("Probate_500_PaymentBreakdown") {

        exec(http("PaymentBreakdown")
          .get("/payment-breakdown")
          .headers(probateHeader)
          .check(csrfCheck)
          .check(substring("Application fee")))

      }

      .pause(1)

      .group("Probate_510_PaymentBreakdownSubmit") {

        exec(http("PaymentBreakdownSubmit")
          .post("/payment-breakdown")
          .headers(probateHeader)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .check(substring("Enter card details"))
          .check(css("input[name='csrfToken']", "value").saveAs("csrf"))
          .check(css("input[name='chargeId']", "value").saveAs("ChargeId")))

      }

      .pause(1)

      .group("Probate_520_CheckCard") {

        exec(http("CheckCard")
          .post(paymentsUrl + "/check_card/#{ChargeId}")
          .headers(probateHeader)
          .formParam("cardNo", "4444333322221111")
          .check(jsonPath("$.accepted").is("true")))

      }

      .pause(1)

      .group("Probate_530_CardDetailsSubmit") {

        exec(http("CardDetailsSubmit")
          .post(paymentsUrl + "/card_details/#{ChargeId}")
          .headers(probateHeader)
          .formParam("chargeId", "#{ChargeId}")
          .formParam("csrfToken", "#{csrf}")
          .formParam("cardNo", "4444333322221111")
          .formParam("expiryMonth", "01")
          .formParam("expiryYear", "27")
          .formParam("cardholderName", "Perf Tester")
          .formParam("cvc", "123")
          .formParam("addressCountry", "GB")
          .formParam("addressLine1", "1 Perf Road")
          .formParam("addressLine2", "")
          .formParam("addressCity", "Perf Town")
          .formParam("addressPostcode", "#{postcode}")
          .formParam("email", "probate@perftest.com")
          .check(substring("Confirm your payment"))
          .check(css("input[name='csrfToken']", "value").saveAs("csrf")))

      }

      .pause(1)

      .group("Probate_540_CardDetailsConfirmSubmit") {

        exec(http("CardDetailsConfirmSubmit")
          .post(paymentsUrl + "/card_details/#{ChargeId}/confirm")
          .headers(probateHeader)
          .formParam("chargeId", "#{ChargeId}")
          .formParam("csrfToken", "#{csrf}")
          .check(substring("Application submitted")))

      }

    )

	setUp(scn.inject(atOnceUsers(1))).protocols(httpProtocol)
}
