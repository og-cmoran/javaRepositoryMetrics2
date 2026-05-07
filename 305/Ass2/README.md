# Assignment 02, Christian Moran

## How to run the application

1. Run Main
2. The app will pop up. In the app window, enter a public GitHub repository URL and click OK to start analysis. 
3. The screen will populate with boxes representing files. Hover the mouse over each box
to see which file it represents and the metrics of that file.

## Assumptions or limitations

- The tool analyzes only files ending in .java.
- Metrics are computed from repository source text and simple pattern matching. Their is nor
a coprehensive java parser.
- Dependency analysis for D and I is limited to files within the repository.
- Abstractness A is binary (0 or 1).
- Can only access repositories that are public or that the github token can access. 
