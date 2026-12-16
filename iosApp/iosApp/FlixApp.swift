import Shared
import SwiftUI

@main
struct FlixApp: App {
    init() {
        #if DEBUG
        AppGraph.shared.start(isDebug: true)
        if let scenario = UserDefaults.standard.string(forKey: "timetableScenario").flatMap(TimetableScenario.companion.fromName) {
            TimetableFakes.shared.useScenario(scenario: scenario)
        }
        #else
        AppGraph.shared.start(isDebug: false)
        #endif
    }

    var body: some Scene {
        WindowGroup {
            TimetableView()
        }
    }
}
