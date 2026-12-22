import SwiftUI

struct ContentView: View {
    private let steps = [
        "Go to the Home Screen and touch and hold an empty area until the apps jiggle.",
        "Tap the Edit button or the + button in the top corner.",
        "Search for \"Football News\".",
        "Choose the small or medium size and tap Add Widget."
    ]

    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            Image(systemName: "sportscourt")
                .font(.system(size: 48))
                .foregroundColor(.accentColor)
            Text("Football News")
                .font(.largeTitle.weight(.bold))
            Text("The news lives in a Home Screen widget. To add it:")
                .font(.body)
            VStack(alignment: .leading, spacing: 12) {
                ForEach(Array(steps.enumerated()), id: \.offset) { index, step in
                    HStack(alignment: .firstTextBaseline, spacing: 12) {
                        Text("\(index + 1).")
                            .font(.body.weight(.semibold))
                        Text(step)
                    }
                }
            }
            Spacer()
        }
        .padding(24)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
