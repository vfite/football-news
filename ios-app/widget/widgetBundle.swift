import Foundation
import SharedDomain
import SwiftUI
import WidgetKit

@main
struct NewsWidgetBundle: WidgetBundle {
    init() {
        do {
            try SharedGraph.shared.start()
        } catch {
            NSLog("SharedGraph failed to start: %@", "\(error)")
        }
    }

    var body: some Widget {
        NewsWidget()
    }
}
