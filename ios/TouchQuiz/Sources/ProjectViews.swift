import SwiftUI

struct ProjectDetailView: View {
    @EnvironmentObject var store: QuizStore
    let project: StudyProject
    @State private var showAdd = false
    @State private var qText = ""
    @State private var aText = ""
    @State private var shareText = ""

    var questions: [StudyQuestion] { store.questions[project.id] ?? [] }

    var body: some View {
        List {
            Section {
                NavigationLink("Flashcards") { FlashcardView(projectId: project.id) }
                NavigationLink("Quiz Me") { QuizView(projectId: project.id) }
                NavigationLink("Select Questions") { SelectionView(projectId: project.id) }
                NavigationLink("Import") { ImportView(projectId: project.id) }
            }
            Section("Study Bank") {
                ForEach(questions) { q in
                    VStack(alignment: .leading) {
                        Text(q.questionText.isEmpty ? "(empty)" : q.questionText)
                        Text(q.type.rawValue + (q.included ? " • included" : " • excluded"))
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
            }
        }
        .navigationTitle(project.title)
        .toolbar {
            Button("+ Q") { showAdd = true }
            Button("Share") {
                if let json = store.export(project: project) {
                    shareText = json
                }
            }
        }
        .sheet(isPresented: $showAdd) {
            NavigationStack {
                Form {
                    TextField("Question", text: $qText)
                    TextField("Answer", text: $aText)
                }
                .navigationTitle("Add Question")
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) { Button("Cancel") { showAdd = false } }
                    ToolbarItem(placement: .confirmationAction) {
                        Button("Add") {
                            store.addQuestion(to: project.id, question: StudyQuestion(
                                projectId: project.id,
                                questionText: qText,
                                answerText: aText,
                                type: .open
                            ))
                            showAdd = false
                            qText = ""
                            aText = ""
                        }
                    }
                }
            }
        }
        .sheet(isPresented: Binding(get: { !shareText.isEmpty }, set: { if !$0 { shareText = "" } })) {
            ShareLink(item: shareText) { Text("Share project") }
                .padding()
        }
    }
}

struct SelectionView: View {
    @EnvironmentObject var store: QuizStore
    let projectId: String

    var body: some View {
        List {
            ForEach(store.questions[projectId] ?? []) { q in
                Toggle(isOn: Binding(
                    get: { q.included },
                    set: { on in
                        var updated = q
                        updated.included = on
                        store.updateQuestion(updated)
                    }
                )) {
                    VStack(alignment: .leading) {
                        Text(q.questionText.prefix(80))
                        Text("Included")
                            .font(.caption)
                    }
                }
            }
        }
        .navigationTitle("Select")
    }
}
