import SwiftUI

@main
struct TouchQuizApp: App {
    @StateObject private var store = QuizStore()
    var body: some Scene {
        WindowGroup {
            NavigationStack {
                ProjectsView()
                    .environmentObject(store)
            }
        }
    }
}

struct ProjectsView: View {
    @EnvironmentObject var store: QuizStore
    @State private var showNew = false
    @State private var newTitle = ""

    var body: some View {
        List {
            ForEach(store.projects) { p in
                NavigationLink(p.title) {
                    ProjectDetailView(project: p)
                }
            }
        }
        .navigationTitle("Touch Quiz")
        .toolbar {
            Button("+") { showNew = true }
        }
        .sheet(isPresented: $showNew) {
            NavigationStack {
                Form {
                    TextField("Title", text: $newTitle)
                }
                .navigationTitle("New Project")
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) { Button("Cancel") { showNew = false } }
                    ToolbarItem(placement: .confirmationAction) {
                        Button("Create") {
                            if !newTitle.isEmpty {
                                store.addProject(title: newTitle)
                            }
                            showNew = false
                            newTitle = ""
                        }
                    }
                }
            }
        }
        .overlay {
            if store.projects.isEmpty {
                Text("No projects yet. Tap + to create one.")
                    .foregroundStyle(.secondary)
            }
        }
    }
}
