import SwiftUI

struct QuizView: View {
    @EnvironmentObject var store: QuizStore
    let projectId: String
    @State private var length = 10
    @State private var includeOpen = true
    @State private var includeSingle = true
    @State private var includeMulti = true
    @State private var feedbackAfterEach = true
    @State private var shuffle = false
    @State private var started = false
    @State private var bank: [StudyQuestion] = []
    @State private var current = 0
    @State private var score = 0
    @State private var finished = false
    @State private var typed = ""
    @State private var selected: Set<Int> = []
    @State private var missed: [Int] = []

    var body: some View {
        Group {
            if !started {
                Form {
                    Section("Length") {
                        Stepper("\(length) questions", value: $length, in: 1...50)
                    }
                    Section("Formats") {
                        Toggle("Open-ended", isOn: $includeOpen)
                        Toggle("Multiple choice", isOn: $includeSingle)
                        Toggle("Multiple correct", isOn: $includeMulti)
                    }
                    Toggle("Feedback after each", isOn: $feedbackAfterEach)
                    Toggle("Shuffle", isOn: $shuffle)
                    Button("Start Quiz") {
                        let all = (store.questions[projectId] ?? []).filter { $0.included }
                        let filtered = all.filter {
                            switch $0.type {
                            case .open: return includeOpen
                            case .singleChoice: return includeSingle
                            case .multiChoice: return includeMulti
                            }
                        }
                        bank = shuffle ? filtered.shuffled() : filtered
                        bank = Array(bank.prefix(length))
                        started = true
                    }
                }
                .navigationTitle("Quiz Settings")
            } else if finished {
                VStack(spacing: 16) {
                    Text("Score: \(score) / \(bank.count)")
                        .font(.largeTitle)
                    Text("Missed: \(missed.count)")
                    if !missed.isEmpty {
                        Button("Retry missed") {
                            bank = missed.map { bank[$0] }
                            current = 0
                            score = 0
                            finished = false
                            missed = []
                        }
                    }
                }
                .navigationTitle("Results")
            } else if bank.isEmpty {
                Text("No questions available.")
            } else {
                let q = bank[current]
                VStack(alignment: .leading, spacing: 16) {
                    Text("\(current + 1)/\(bank.count)")
                    Text(q.questionText).font(.title3)
                    if q.type == .open {
                        TextField("Your answer", text: $typed).textFieldStyle(.roundedBorder)
                        Button("Check") {
                            let ok = typed.trimmingCharacters(in: .whitespaces).lowercased() == q.answerText.trimmingCharacters(in: .whitespaces).lowercased()
                            if ok { score += 1 } else { missed.append(current) }
                            advance()
                            typed = ""
                        }
                    } else {
                        ForEach(Array(q.choices.enumerated()), id: \.offset) { i, choice in
                            Toggle(choice, isOn: Binding(
                                get: { selected.contains(i) },
                                set: { on in if on { selected.insert(i) } else { selected.remove(i) } }
                            ))
                        }
                        Button("Submit") {
                            let correct = Set(q.correctIndices)
                            let ok = selected == correct
                            if ok { score += 1 } else { missed.append(current) }
                            selected = []
                            advance()
                        }
                    }
                }
                .padding()
                .navigationTitle("Quiz")
            }
        }
    }

    private func advance() {
        if current == bank.count - 1 { finished = true } else { current += 1 }
    }
}
