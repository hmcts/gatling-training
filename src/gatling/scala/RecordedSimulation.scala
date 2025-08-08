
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
    .acceptHeader("text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
    .acceptEncodingHeader("gzip, deflate, br")
    .acceptLanguageHeader("en-US,en;q=0.5")
    .userAgentHeader("Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:141.0) Gecko/20100101 Firefox/141.0")

  private val headers_0 = Map("Accept" -> "*/*")


  private val headers_17 = Map(
  		"Origin" -> "https://idam-web-public.perftest.platform.hmcts.net",
  		"Priority" -> "u=0, i",
  		"Sec-Fetch-Dest" -> "document",
  		"Sec-Fetch-Mode" -> "navigate",
  		"Sec-Fetch-Site" -> "same-origin",
  		"Sec-Fetch-User" -> "?1",
  		"Upgrade-Insecure-Requests" -> "1"
  )

  private val headers_23 = Map(
  		"Priority" -> "u=0, i",
  		"Sec-Fetch-Dest" -> "document",
  		"Sec-Fetch-Mode" -> "navigate",
  		"Sec-Fetch-Site" -> "same-origin",
  		"Sec-Fetch-User" -> "?1",
  		"Upgrade-Insecure-Requests" -> "1"
  )

  private val headers_42 = Map(
  		"Origin" -> "https://probate.perftest.platform.hmcts.net",
  		"Priority" -> "u=0, i",
  		"Sec-Fetch-Dest" -> "document",
  		"Sec-Fetch-Mode" -> "navigate",
  		"Sec-Fetch-Site" -> "same-origin",
  		"Sec-Fetch-User" -> "?1",
  		"Upgrade-Insecure-Requests" -> "1"
  )

  private val headers_115 = Map(
  		"Accept" -> "*/*",
  		"Origin" -> "https://card.payments.service.gov.uk",
  		"Sec-Fetch-Dest" -> "empty",
  		"Sec-Fetch-Mode" -> "cors",
  		"Sec-Fetch-Site" -> "same-origin"
  )

  private val headers_116 = Map(
  		"Origin" -> "null",
  		"Priority" -> "u=0, i",
  		"Sec-Fetch-Dest" -> "document",
  		"Sec-Fetch-Mode" -> "navigate",
  		"Sec-Fetch-Site" -> "same-origin",
  		"Sec-Fetch-User" -> "?1",
  		"Upgrade-Insecure-Requests" -> "1"
  )

  private val headers_117 = Map(
  		"Origin" -> "https://card.payments.service.gov.uk",
  		"Priority" -> "u=0, i",
  		"Sec-Fetch-Dest" -> "document",
  		"Sec-Fetch-Mode" -> "navigate",
  		"Sec-Fetch-Site" -> "same-origin",
  		"Sec-Fetch-User" -> "?1",
  		"Upgrade-Insecure-Requests" -> "1"
  )

  private val headers_82 = Map(
    "Origin" -> "https://pcq.perftest.platform.hmcts.net",
    "Priority" -> "u=0, i",
    "Sec-Fetch-Dest" -> "document",
    "Sec-Fetch-Mode" -> "navigate",
    "Sec-Fetch-Site" -> "same-origin",
    "Sec-Fetch-User" -> "?1",
    "Upgrade-Insecure-Requests" -> "1"
  )


  private val uri5 = "https://idam-web-public.perftest.platform.hmcts.net"

  private val uri9 = "https://card.payments.service.gov.uk"

  def csrfCheck: CheckBuilder[CssCheckType, NodeSelector]
    = css("input[name='_csrf']", "value").saveAs("csrf");



  val userFeeder = csv("users.csv")
  val postCodeFeeder = csv("postcodes.csv").random

  private val scn = scenario("RecordedSimulation")
    .exitBlockOnFail(
      feed(userFeeder)
      .feed(postCodeFeeder)
      .exec(
        // probate homepage,
        http("Homepage")
          .get("/")
          .headers(headers_0)
        .check(regex("state=([a-z0-9-]+)&nonce").saveAs("state"))
        .check(csrfCheck),
        pause(1),
        http("login")
          .post(uri5 + "/login?ui_locales=en&response_type=code&state=#{state}&client_id=probate&redirect_uri=https%3A%2F%2Fprobate.perftest.platform.hmcts.net%2Foauth2%2Fcallback")
          .headers(headers_17)
          .formParam("username", "#{user}")
          .formParam("password", "#{password}")
          .formParam("selfRegistrationEnabled", "true")
          .formParam("_csrf", "#{csrf}")
          .check(regex("Probate gives you the legal|Start a new application")),
        pause(1),
        // click continue,
        http("createApplication")
          .get("/death-certificate")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("Do you have the death certificate?")),
        pause(1),
        // application,
        http("DeathCertificate")
          .post("/death-certificate")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("deathCertificate", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Is the original death certificate in English?")),
        pause(2),
        http("death-certificate-english")
          .post("/death-certificate-english")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("deathCertificateInEnglish", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Did the person who died live permanently in England or Wales, or intend to return here?")),
        pause(1),
        http("deceased-domicile")
          .post("/deceased-domicile")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("domicile", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Did the person die on or after 1 January 2022?")),
        pause(2),
        http("DateOfDeath")
          .post("/ee-deceased-dod")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("eeDeceasedDod", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Have you worked out the estate")),
        pause(2),
        http("IsEstateValued")
          .post("/ee-estate-valued")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("eeEstateValued", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Did the person who died leave a will?")),
        pause(1),
        http("WillLeft")
          .post("/will-left")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("left", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Do you have the original will and any codicils?")),
        pause(1),
        http("OriginalWill")
          .post("/will-original")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("original", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Are you named as an executor on the will or a codicil?")),
        pause(2),
        http("ApplicantExecutor")
          .post("/applicant-executor")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("executor", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Are all the executors able to make their own decisions?")),
        pause(1),
        http("MentalCapacity")
          .post("/mental-capacity")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("mentalCapacity", "optionYes")
          .formParam("isSaveAndClose", "false")
        .check(substring("Apply for probate")),
        pause(2),
        // prepare application,
        http("BilingualGop")
          .get("/bilingual-gop")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("Do you require a bilingual grant in English and Welsh?")),
        pause(1),
        http("postBilingualGop")
          .post("/bilingual-gop")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("bilingual", "optionNo")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What is the full name of the person who died?")),
        pause(2),
        http("DeceasedName")
          .post("/deceased-name")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("firstName", "Arthur")
          .formParam("lastName", "Morgan")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("exactly how the name is written on the will?")),
        pause(2),
        http("DeceasedNameAsOnWill")
          .post("/deceased-name-as-on-will")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("nameAsOnTheWill", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What was their date of birth?")),
        pause(2),
        http("deceased-dob")
          .post("/deceased-dob")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("dob-day", "12")
          .formParam("dob-month", "04")
          .formParam("dob-year", "1945")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What was the date that they died?")),
        pause(2),
        http("deaceased-dod")
          .post("/deceased-dod")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("dod-day", "01")
          .formParam("dod-month", "01")
          .formParam("dod-year", "2025")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("permanent address at the time of their death?")),
        pause(2),
        http("find-address")
          .post("/find-address")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("postcode", "#{postcode}")
          .formParam("referrer", "DeceasedAddress")
          .formParam("addressFound", "none")
          .check(csrfCheck)
          .check(regex("value=\"0\" >(.*)<\\/option>").transform(x => x.split(", ")).saveAs("fullAddressList"))
      )
        .exec(
          session => {
            val fullAddressList = session("fullAddressList").as[Array[String]]
            println(fullAddressList.mkString("Array(", ", ", ")"))
            session.set("addressLast", fullAddressList.last)
        }
      )
        .exec(
        pause(2),
        http("deceased-address")
          .post("/deceased-address")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("addressLine1", "#{fullAddressList(0)}")
          .formParam("addressLine2", "#{fullAddressList(1)}")
          .formParam("addressLine3", "#{fullAddressList(2)}")
          .formParam("postTown", "London")
          .formParam("newPostCode", "#{addressLast}")
          .formParam("country", "United Kingdom")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
          .check(substring("die in England or Wales?")),
        pause(1),
        http("died-eng-or-wales")
          .post("/died-eng-or-wales")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("diedEngOrWales", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Do you have a death certificate or an interim death certificate?")),
        pause(1),
        http("certificate-interim")
          .post("/certificate-interim")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("deathCertificate", "optionDeathCertificate")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Have you checked whether you need to report the estate value to HMRC?")),
        pause(1),
        http("calc-check")
          .post("/calc-check")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("calcCheckCompleted", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Which forms did you submit to HMRC?")),
        pause(1),
        http("NewSubmittedToHmrc")
          .post("/new-submitted-to-hmrc")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("ihtFormEstateId", "optionIHT400")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Have you received a letter from HMRC with your unique probate code?")),
        pause(1),
        http("HmrcLetter")
          .post("/hmrc-letter")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("hmrcLetterId", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Enter the unique probate code HMRC sent you")),
        pause(1),
        http("probate-code")
          .post("/unique-probate-code")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("uniqueProbateCodeId", "CTS 040523 1104 3tpp s8e9")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What are the values of assets for probate?")),
        pause(1),
        http("probate-estate-values")
          .post("/probate-estate-values")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("grossValueField", "10000000000")
          .formParam("netValueField", "10000000000")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("have assets in another name?")),
        pause(2),
        http("deceased-alias")
          .post("/deceased-alias")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("alias", "optionNo")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("get married or form a civil partnership after the will was signed?")),
        pause(1),
        http("deceased-married")
          .post("/deceased-married")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("married", "optionNo")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Does the will have any damage or marks?")),
        pause(2),
        http("willHasDamage")
          .post("/will-has-damage")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("otherDamageDescription", "")
          .formParam("willHasVisibleDamage", "optionNo")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Were any codicils made to the will?")),
        pause(2),
        http("willCodicils")
          .post("/will-codicils")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("codicils", "optionNo")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
          .check(substring("leave any other written wishes?")),
        pause(3),
        http("deceased-written-wishes")
          .post("/deceased-written-wishes")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("deceasedWrittenWishes", "optionNo")
          .formParam("isSaveAndClose", "false")
        .check(substring("Apply for probate")),
        pause(2),
        // task list,
        http("appcant-task-list")
          .get("/applicant-name")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("What is your full name?")),
        pause(1),
        http("applicant-name")
          .post("/applicant-name")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("firstName", "John")
          .formParam("lastName", "Marston")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("Check the original will and codicils now")),
        pause(3),
        http("ApplicantNameAsOnWill")
          .post("/applicant-name-as-on-will")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("nameAsOnTheWill", "optionYes")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What is your phone number?")),
        http("applicant-phone")
          .post("/applicant-phone")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("phoneNumber", "09728461939")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("What is your address?")),
        http("Address")
          .post("/find-address")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("postcode", "NW11NW")
          .formParam("referrer", "ApplicantAddress")
          .formParam("addressFound", "none")
          .check(csrfCheck),
        http("request_78")
          .post("/applicant-address")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("addressLine1", "Flat 100")
          .formParam("addressLine2", "Godwin Court")
          .formParam("addressLine3", "Crowndale Road")
          .formParam("postTown", "London")
          .formParam("newPostCode", "NW1 1NW")
          .formParam("country", "United Kingdom")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
          .check(substring("Check the original will now")),
        http("check-will-executors")
          .post("/check-will-executors")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
        .check(substring("Are there any other executors named?")),
        http("executors-named")
          .post("/executors-named")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("executorsNamed", "optionNo")
          .formParam("executorsNamedChecked", "true")
          .formParam("isSaveAndClose", "false")
        .check(substring("Equality and diversity questions"))
        .check(csrfCheck),
        pause(1),
        http("DiversityQuestions")
          .post("https://pcq.perftest.platform.hmcts.net/opt-out")
          .headers(headers_82)
          .formParam("_csrf", "#{csrf}")
          .formParam("opt-out-button", "")
          .check(substring("Apply for probate")),
        // Legal Declaration,
        http("declaration")
          .get("/summary/declaration")
          .headers(headers_23)
        .check(substring("Check your answers")),
        pause(1),
        http("postDeclaration")
          .get("/declaration")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("Check the legal statement and make your declaration")),
        pause(1),
        http("declaration-submit")
          .post("/declaration")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("declarationCheckbox", "true")
          .formParam("isSaveAndClose", "false")
        .check(substring("Apply for probate")),
        pause(1),
        // Submit,
        http("request_103")
          .get("/copies-uk")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("How many extra official copies of the grant do you need for use in the UK?")),
        pause(1),
        http("CopiesUk")
          .post("/copies-uk")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("uk", "1")
          .formParam("isSaveAndClose", "false")
          .check(csrfCheck)
        .check(substring("have assets outside the UK?")),
        pause(3),
        http("AssetsOverseas")
          .post("/assets-overseas")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("assetsoverseas", "optionNo")
          .formParam("isSaveAndClose", "false")
        .check(substring("Check your answers")),
        pause(1),
        http("getPaymentBreakdown")
          .get("/payment-breakdown")
          .headers(headers_23)
          .check(csrfCheck)
        .check(substring("Payment")),
        pause(2),
        http("PostPaymentBreakdown")
          .post("/payment-breakdown")
          .headers(headers_42)
          .formParam("_csrf", "#{csrf}")
          .formParam("isSaveAndClose", "false")
          .check(css("input[name='csrfToken']", "value").saveAs("csrf"))
        .check(substring("Enter card details"))
          .check(css("#charge-id","value").saveAs("chargeId")),
        pause(1),
        http("check_card")
          .post(uri9 + "/check_card/#{chargeId}")
          .headers(headers_115)
          .formParam("cardNo", "4444333322221111"),
        pause(1),
        http("card_details")
          .post(uri9 + "/card_details/#{chargeId}")
          .headers(headers_116)
          .formParam("chargeId", "#{chargeId}")
          .formParam("csrfToken", "#{csrf}")
          .formParam("cardNo", "4444333322221111")
          .formParam("expiryMonth", "10")
          .formParam("expiryYear", "27")
          .formParam("cardholderName", "awfaesfg")
          .formParam("cvc", "452")
          .formParam("addressLine1", "Perf test")
          .formParam("addressLine2", "")
          .formParam("addressCity", "TestLondon")
          .formParam("addressCountry", "GB")
          .formParam("addressPostcode", "SW10NG")
          .formParam("email", "asfga3@perf.com")
          .check(css("input[name='csrfToken']", "value").saveAs("csrf"))
        .check(substring("Confirm your payment")),
        pause(5),
        http("ReferenceNumber")
          .post(uri9 + "/card_details/#{chargeId}/confirm")
          .headers(headers_117)
          .formParam("csrfToken", "#{csrf}")
          .formParam("chargeId", "#{chargeId}")
          .check(substring("Application submitted"))
          .check(css("p > span ~ strong").saveAs("referenceNumber"))
      )
        .exec(
          session => {
            val referenceNumber = session("referenceNumber").as[String]
            println(referenceNumber)
            session.set("referenceNumber", referenceNumber)
          }
        )
  )

	setUp(scn.inject(atOnceUsers(1))).protocols(httpProtocol)
}
