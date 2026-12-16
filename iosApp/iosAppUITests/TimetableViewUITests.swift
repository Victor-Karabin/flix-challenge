import XCTest

final class TimetableViewUITests: XCTestCase {
    private let timeout: TimeInterval = 10
    private var app = XCUIApplication()

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    @MainActor
    private func launch(_ scenario: String, locale: String = "en_GB") {
        app = XCUIApplication()
        app.launchArguments = ["-timetableScenario", scenario, "-AppleLocale", locale, "-AppleLanguages", "(en)"]
        app.launchEnvironment["TZ"] = "America/Los_Angeles"
        app.launch()
    }

    @MainActor
    private func row(containing text: String) -> XCUIElement {
        app.descendants(matching: .any)
            .matching(identifier: TimetableIdentifier.row.rawValue)
            .matching(NSPredicate(format: "label CONTAINS %@", text))
            .firstMatch
    }

    @MainActor
    private func assertRow(containing text: String, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertTrue(row(containing: text).waitForExistence(timeout: timeout), "no row with \(text)", file: file, line: line)
    }

    @MainActor
    private func pullToRefresh() {
        let list = app.descendants(matching: .any)[TimetableIdentifier.list.rawValue]
        let top = list.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.2))
        top.press(forDuration: 0.1, thenDragTo: list.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.9)))
    }

    @MainActor
    func test_launch_showsDeparturesFromFakeSource() {
        launch("Content")

        assertRow(containing: "N160")
        XCTAssertTrue(row(containing: "Trieste (Autostazione)").exists)
        XCTAssertTrue(row(containing: "Hamburg ZOB").exists)
    }

    @MainActor
    func test_departureTime_isInStationZone() {
        launch("Content", locale: "en_GB")

        assertRow(containing: "21:30")
        XCTAssertTrue(row(containing: "00:15").exists)
    }

    @MainActor
    func test_lateDeparture_showsLateLabelAndBothTimes() {
        launch("Content", locale: "en_GB")

        assertRow(containing: "Late, departs 23:05, scheduled 22:40")
        XCTAssertTrue(row(containing: "Line N171 to Kraków").exists)
        XCTAssertFalse(row(containing: "N160").label.contains("Late"))
    }

    @MainActor
    func test_missingFields_showDash() {
        launch("MissingFields")

        assertRow(containing: "not available")
    }

    @MainActor
    func test_empty_showsEmptyMessage() {
        launch("Empty")

        XCTAssertTrue(app.staticTexts["No departures"].waitForExistence(timeout: timeout))
        XCTAssertTrue(app.descendants(matching: .any)[TimetableIdentifier.empty.rawValue].exists)
    }

    @MainActor
    func test_noConnectionThenRetry_showsDepartures() {
        launch("NoConnectionThenContent")

        XCTAssertTrue(app.buttons[TimetableIdentifier.retry.rawValue].waitForExistence(timeout: timeout))
        app.buttons[TimetableIdentifier.retry.rawValue].tap()

        assertRow(containing: "N160")
    }

    @MainActor
    func test_serverError_showsServerMessage() {
        launch("Server")

        XCTAssertTrue(app.staticTexts["Timetable unavailable"].waitForExistence(timeout: timeout))
    }

    @MainActor
    func test_unexpectedData_showsMessage() {
        launch("UnexpectedData")

        XCTAssertTrue(app.staticTexts["Can't show the timetable"].waitForExistence(timeout: timeout))
    }

    @MainActor
    func test_pullToRefresh_keepsDepartures() {
        launch("PartialThenContent")
        assertRow(containing: "N160")
        XCTAssertFalse(row(containing: "Hamburg ZOB").exists)

        pullToRefresh()

        assertRow(containing: "Hamburg ZOB")
        XCTAssertTrue(row(containing: "N160").exists)
    }

    @MainActor
    func test_failedRefresh_showsBannerAndKeepsDepartures() {
        launch("ContentThenRefreshFails")
        assertRow(containing: "N160")

        pullToRefresh()

        XCTAssertTrue(app.staticTexts["Couldn't refresh. Check your connection."].waitForExistence(timeout: timeout))
        XCTAssertTrue(row(containing: "N160").exists)
    }

    @MainActor
    func test_failedRefreshThenRetry_refreshesAndKeepsDepartures() {
        launch("ContentThenRefreshFails")
        assertRow(containing: "N160")
        pullToRefresh()
        let retry = app.buttons[TimetableIdentifier.refreshErrorRetry.rawValue]
        XCTAssertTrue(retry.waitForExistence(timeout: timeout))

        retry.tap()

        let banner = app.staticTexts["Couldn't refresh. Check your connection."]
        XCTAssertTrue(banner.waitForNonExistence(timeout: timeout))
        XCTAssertTrue(row(containing: "N160").exists)
        XCTAssertTrue(app.activityIndicators[TimetableIdentifier.refreshing.rawValue].waitForNonExistence(timeout: timeout))
    }

    @MainActor
    func test_failedRefreshThenDismiss_hidesBannerAndKeepsDepartures() {
        launch("ContentThenRefreshFails")
        assertRow(containing: "N160")
        pullToRefresh()
        let dismiss = app.buttons["Dismiss"]
        XCTAssertTrue(dismiss.waitForExistence(timeout: timeout))

        dismiss.tap()

        let banner = app.staticTexts["Couldn't refresh. Check your connection."]
        XCTAssertTrue(banner.waitForNonExistence(timeout: timeout))
        XCTAssertTrue(row(containing: "N160").exists)
    }
}
