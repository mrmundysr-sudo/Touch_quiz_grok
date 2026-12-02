import SwiftUI

struct FlashcardView: View {
    @EnvironmentObject var store: QuizStore
    let projectId: String
    @State private var index = 0
    @State private var revealed = false

    var study: [StudyQuestion] {
        (store.questions[projectId] ?? []).filter { $0.included }
    }

    var body: some View {
        if study.isEmpty {
            Text("No questions selected.")
                .navigationTitle("Flashcards")
        } else {
            let q = study[index]
            VStack(spacing: 20) {
                Text(revealed ? (q.answerText.isEmpty ? "(no answer)" : q.answerText) : q.questionText)
                    .font(.title2)
                    .multilineTextAlignment(.center)
                    .padding()
                    .frame(maxWidth: .infinity, minHeight: 200)
                    .background(RoundedRectangle(cornerRadius: 12).fill(Color(.secondarySystemBackground)))
                    .onTapGesture { revealed.toggle() }
                if revealed && !q.explanation.isEmpty {
                    Text("Notes: \(q.explanation)")
                        .font(.body)
                }
                HStack {
                    Button("Prev") { index = max(0, index - 1); revealed = false }
                    Button("Next") { index = min(study.count - 1, index + 1); revealed = false }
                }
                HStack {
                    Button("Review again") { /* track */ }
                    Button("Got it") { /* track */ }
                }
            }
            .padding()
            .navigationTitle("Flashcards")
        }
    }
}

struct QuizView: View {
    @EnvironmentObject var store: QuizStore
    let projectId: String
    @State private var bank: [StudyQuestion] = []
    @State private var current = 0
    @State private var score = 0
    @State private var finished = false
    @State private var typed = ""
    @State private var selected: Set<Int> = []

    var body: some View {
        Group {
            if finished {
                VStack {
                    Text("Score: \(score) / \(bank.count)")
                        .font(.largeTitle)
                    Button("Done") { /* pop */ }
                }
            } else if bank.isEmpty {
                Text("No questions available.")
            } else {
                let q = bank[current]
                VStack(alignment: .leading, spacing: 16) {
                    Text("\(current + 1)/\(bank.count)")
                    Text(q.questionText)
                        .font(.title3)
                    if q.type == .open {
                        TextField("Your answer", text: $typed)
                            .textFieldStyle(.roundedBorder)
                        Button("Check") {
                            let ok = typed.trimmingCharacters(in: .whitespaces).lowercased() == q.answerText.trimmingCharacters(in: .whitespaces).lowercased()
                            if ok { score += 1 }
                            advance()
                            typed = ""
                        }
                    } else {
                        ForEach(Array(q.choices.enumerated()), id: \.offset) { i, choice in
                            Toggle(choice, isOn: Binding(
                                get: { selected.contains(i) },
                                set: { on in
                                    if on { selected.insert(i) } else { selected.remove(i) }
                                }
                            ))
                        }
                        Button("Submit") {
                            let correct = Set(q.correctIndices)
                            if selected == correct { score += 1 }
                            selected = []
                            advance()
                        }
                    }
                }
                .padding()
            }
        }
        .navigationTitle("Quiz")
        .onAppear {
            bank = (store.questions[projectId] ?? []).filter { $0.included }.shuffled().prefix(10).map { $0 }
        }
    }

    private func advance() {
        if current == bank.count - 1 { finished = true } else { current += 1 }
    }
}

struct ImportView: View {
    @EnvironmentObject var store: QuizStore
    let projectId: String
    @State private var pasted = ""
    @State private var status = ""

    var body: some View {
        Form {
            Section("Paste text") {
                TextEditor(text: $pasted)
                    .frame(height: 180)
                Button("Accept into project") {
                    let lines = pasted.components(separatedBy: .newlines).map { $0.trimmingCharacters(in: .whitespaces) }.filter { !$0.isEmpty }
                    var count = 0
                    var i = 0
                    while i < lines.count {
                        let q = lines[i]
                        let a = i + 1 < lines.count ? lines[i + 1] : ""
                        store.addQuestion(to: projectId, question: StudyQuestion(
                            projectId: projectId,
                            questionText: q,
                            answerText: a,
                            type: .open
                        ))
                        count += 1
                        i += 2
                    }
                    status = "Added \(count) questions."
                }
                if !status.isEmpty { Text(status) }
            }
            Section {
                Text("Photo / PDF / web import and full box/swipe workup reuse Touch Recipe patterns. Handwriting is entered manually.")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .navigationTitle("Import")
    }
}
