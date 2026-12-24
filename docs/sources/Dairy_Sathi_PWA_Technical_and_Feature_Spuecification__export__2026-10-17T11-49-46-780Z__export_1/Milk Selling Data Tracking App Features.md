**User**: This is amul app where i can track all my milk selling data.

**Gemini**:

## Amul Farmers App Overview

The application displays real-time milk collection data. It works automatically without manual entry by the farmer.

### Core Data Features

- **Milk Quality:** It tracks the total quantity, fat percentage, and SNF (Solids-Not-Fat) of the milk.
- **Shift Details:** The dashboard shows data for the last four milk pouring shifts.
- **Financials:** It displays the exact payment amount, milk rate, and bank transaction records.
- **Analytics:** It provides charts and comparisons for daily, monthly, and yearly milk data.

---

Which specific data features from this application do you want to prioritize for your own mobile application development?

**User**: This app also provide month wise and date wise milk reports. I want to add a feature in my app so I can upload these reports and app fetch data and import in my app. What do you think?

**Gemini**:

## Feasibility Analysis

This feature is highly valuable. It removes the need for manual data entry. Farmers pour milk twice a day, so entering daily numbers by hand causes friction and mistakes. Automatic importing solves this problem.

## Data Structure to Extract

The report contains structured table data. The application must extract seven key data points from each row:

- **Date** (e.g., 01-07-2026)\[cite: 2\]
- **Shift** (M for Morning, E for Evening)\[cite: 2\]
- **Liters** (Volume of milk)\[cite: 2\]
- **Fat Percentage**\[cite: 2\]
- **SNF Percentage**\[cite: 2\]
- **Rate per Liter**\[cite: 2\]
- **Total Amount**\[cite: 2\]

## Technical Pipeline

1. **File Upload:** The user uploads a PDF or a screenshot image of the Amul report.
2. **Text Extraction:** The application reads the raw text. For PDFs, it reads the digital text layer. For images, it uses Optical Character Recognition (OCR).
3. **Data Parsing:** The application cleans the raw text and converts it into structured database rows.
4. **Validation:** The application sums up the individual daily liters and amounts. It verifies if the calculated sum matches the "Total" row provided at the bottom of the report\[cite: 2, 3\].

## Critical Technical Risks

Your raw data shows formatting errors that will break basic parsing code:

- **Column Shifting:** In the June report, the layout changes unexpectedly. On June 15, the Fat value (`4.1`) moves into the Liter column next to `22.99`\[cite: 3\]. On June 23, the order flips entirely, placing the Fat value (`3.9`) before the Liter value (`27.30`)\[cite: 3\].
- **Parser Failure:** If you use rigid text-matching rules (like standard Regular Expressions based on fixed column positions), the code will misread the data or crash when columns shift\[cite: 3\]. You will need a flexible layout-aware parser or a vision-language model to interpret these errors accurately.
- **App Updates:** If the Amul application updates its report layout in the future, your parsing logic will require immediate updates to prevent application crashes.

---

Do you plan to handle this data parsing directly on the user's phone using local libraries, or will you upload the files to a cloud server for processing?

**User**: In PDF reader i can't see any problem, it's all looks good.

**Gemini**:

## The Difference Between Visual Layout and Text Data

A PDF reader shows the visual layout. The human eye sees a clean table because the software places text at exact positions on the screen.

A PDF parser reads the raw text data layer. In the raw data for the June report, the text pieces are mixed together\[cite: 3\]:

- **June 15:** The data combines the numbers into `22.99 4.1`\[cite: 3\].
- **June 23:** The data combines the numbers into `3.9 27.30`\[cite: 3\].

---

### Why This Happens

- **No Real Tables:** PDF files do not contain actual tables, rows, or columns. They only contain independent words and lines drawn on a page.
- **Creation Order:** The software that generates the PDF often writes the words into the file in a random order. The PDF reader uses hidden position coordinates to display them correctly, but the underlying text stream remains out of order.

---

### Technical Solution

Your application cannot read the text line by line using simple code. To fix this, your application must use a **layout-aware PDF parser**. This type of library reads the exact horizontal and vertical coordinates of every word to rebuild the table accurately before importing the data.

**User**: I provide you two screenshots, what is it actually looking like.

**Gemini**:

## Visual Appearance vs. Internal Data

Visually, the screenshots show a perfect table. Every number sits inside its own clean box. The rows and columns line up exactly.

---

### The Internal Problem

A PDF file does not have real table cells. It works like a digital canvas. The file contains separate pieces of text and exact screen coordinates for each piece.

For example, on June 15, the internal PDF code says\[cite: 3\]:

- Draw `4.1` at horizontal position 150\[cite: 3\].
- Draw `22.99` at horizontal position 100\[cite: 3\].

The human eye automatically reads from left to right. You see `22.99` and then `4.1`\[cite: 3\].

However, a basic program reads the text in the exact order it was saved inside the file layer. If the software that generated the PDF saved the number `4.1` before the number `22.99`, a standard text reader will pull `4.1` first\[cite: 3\]. This is why the raw data layer looked mixed up.

---

### Development Conclusion

The PDF file itself does not need to be fixed. The visual file is correct.

Your mobile application cannot use a basic line-by-line text reader. Your application must use a **coordinate-based PDF library**. The library must read the horizontal and vertical positions of each number to sort them into the correct database columns.

**User**: What is coordinate-based PDF library and what is best package present?

**Gemini**:

## What is a Coordinate-Based PDF Library?

A coordinate-based PDF library is a parsing tool that extracts text elements along with their exact spatial coordinates ($X$ and $Y$ positions) on the page grid.

Standard PDF parsers read the internal text stream sequentially, which causes errors when the underlying code structure is out of order. A coordinate-based parser ignores the internal file sequence and relies strictly on geometry to reconstruct the layout.

### How it Works

- **Vertical Alignment (**$Y$**-axis):** The library groups text fragments sharing the same, or highly similar, vertical positions into distinct rows.
- **Horizontal Alignment (**$X$**-axis):** The library sorts the text fragments within a single row from left to right based on their horizontal starting positions to define columns.
- **Bounding Boxes:** Every character or word is treated as an object with properties: `text`, `x_min`, `y_min`, `x_max`, and `y_max`.

---

## Best Packages for Coordinate-Based Extraction

The choice of package depends on the environment where the data processing occurs.

### 1. JavaScript / Node.js Environment

If processing occurs directly within a web application or mobile client, JavaScript libraries are required.

- **PDF.js (Mozilla):** \* **Mechanism:** The core library behind Firefox's PDF reader. The `getTextContent()` method returns an array of text items, where each item includes a `transform` matrix containing the exact text coordinates.
  - **Pros:** Highly reliable, heavily maintained, and runs natively in modern browser environments.
- **pdf2json:**
  - **Mechanism:** A Node.js module that converts PDF binaries into structured JSON.
  - **Pros:** Outputs an explicit object mapping for every text element with properties for structural positioning coordinates ($x$ and $y$).

### 2. Python Environment

If processing occurs on a cloud backend server, Python offers specialized libraries for structural extraction.

- **pdfplumber:**
  - **Mechanism:** Built on top of `pdfminer.six`. It treats every page element (words, lines, rectangles) as a structured dictionary containing precise geometric coordinates.
  - **Pros:** Highly accurate for layout-dependent parsing. It features built-in table detection logic (`extract_table()`) that automatically groups text by intersecting vertical and horizontal grid lines.
- **Camelot:**
  - **Mechanism:** A specialized library designed exclusively to extract tables from PDFs. It uses two methods: *Lattice* (looks for visual grid lines using OpenCV) and *Stream* (uses whitespace coordinates to infer columns).
  - **Pros:** Excellent for generating structured Pandas DataFrames directly from visual tables.

---

Which programming language or platform environment are you using to build your application?

**User**: What package do you recommend, what is most relevant to my app for javascript?

**Gemini**:

## Recommended JavaScript Package

For an offline-first progressive web application running directly in the browser, the recommended library is **PDF.js** by Mozilla (`pdfjs-dist`).

### Why It Fits Your Application Architecture

- **Runs Locally:** It executes completely inside the client browser client-side. It does not require an external backend server, which aligns with an offline-first architecture using local databases.
- **Coordinate Extraction:** The library exposes the precise geometric position of every text fragment via a geometric property named `transform`. This allows you to sort displaced columns by their actual coordinates.
- **Backend Alternative:** If you choose to process files in a cloud environment instead, use **pdf.js-extract**. It is a Node.js package that simplifies coordinate data into direct horizontal and vertical properties.

---

## Technical Data Structure from PDF.js

When you load a document page and call the `page.getTextContent()` method, the library returns an array of text item objects. Each extracted text piece uses the following data structure:

```json
{
  "str": "22.99",
  "dir": "ltr",
  "width": 25.4,
  "height": 10.0,
  "transform": [10, 0, 0, 10, 150.5, 420.2]
}
```

### Decoding the Transform Array

The `transform` array represents a coordinate matrix containing six numerical values:

$$
\text{transform} = [a, b, c, d, e, f]
$$

- **Index 4 (**$e$**):** This represents the exact horizontal ($X$) starting coordinate on the page canvas. Use this value to identify the specific column (e.g., separating Liters from Fat values).
- **Index 5 (**$f$**):** This represents the exact vertical ($Y$) coordinate on the page canvas. Use this value to group separate text objects into the same row.

---

## Parsing Algorithm Logic

To correct the structural text shifting found in the raw data report layers, your JavaScript processing code must execute these steps:

1. **Vertical Grouping (**$Y$**-Axis):** Scan all items and group text fragments that share the same vertical coordinate into a single row array. Allow a tolerance threshold of 2 to 3 units to account for minor printing alignment shifts.
2. **Horizontal Sorting (**$X$**-Axis):** Sort the elements inside each individual row array from left to right based on their horizontal starting value.
3. **Database Mapping:** Map the strictly ordered array elements directly into your structured data fields: `[Date, Shift, Liter, Fat, SNF, Rate, Amount]`.

---

Do you want to write this parsing logic directly inside the client-side browser application files, or do you prefer to handle it using serverless cloud functions?

**User**: Parsing logic locally.

**Gemini**:

## Local PDF Parsing Architecture

To process the Amul PDF report directly inside a browser application, you must include the PDF.js library and implement a coordinate-sorting algorithm. This approach requires no external server and works offline.

### 1. Include the Library

Add the core PDF.js library to your application using a CDN link.

```html
<script src="https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js"></script>
<script>
  // Set the worker source path for background processing
  pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js';
</script>
```

---

### 2. Implementation Code

This script reads the uploaded file, extracts every text piece, groups them into rows using their vertical position, and sorts them from left to right using their horizontal position.

```javascript
async function parseLocalMilkPDF(fileFile) {
  const reader = new FileReader();
  
  reader.onload = async function(e) {
    const arrayBuffer = e.target.result;
    
    // Load the PDF document binary data
    const loadingTask = pdfjsLib.getDocument({ data: arrayBuffer });
    const pdf = await loadingTask.promise;
    
    let allExtractedRows = [];

    // Loop through every page in the document
    for (let pageNum = 1; pageNum <= pdf.numPages; pageNum++) {
      const page = await pdf.getPage(pageNum);
      const textContent = await page.getTextContent();
      
      // Step 1: Group raw items by their vertical coordinate (Y-axis)
      const rowMap = {};
      const yTolerance = 3; // Pixels allowance for minor printing shifts

      textContent.items.forEach(item => {
        const text = item.str.trim();
        if (!text) return; // Skip empty text entries

        // index 5 is the Y coordinate on the page canvas
        const yPos = item.transform[5]; 
        // index 4 is the X coordinate on the page canvas
        const xPos = item.transform[4]; 

        // Find if a row already exists within the vertical tolerance area
        let foundY = Object.keys(rowMap).find(existingY => Math.abs(existingY - yPos) <= yTolerance);

        if (!foundY) {
          foundY = yPos;
          rowMap[foundY] = [];
        }

        rowMap[foundY].push({ text: text, x: xPos });
      });

      // Step 2: Sort text items within each row from left to right (X-axis)
      const sortedRows = Object.keys(rowMap)
        .sort((a, b) => b - a) // Sort rows top-to-bottom (PDF Y-axis goes upward)
        .map(yKey => {
          // Sort individual items inside the row by horizontal X coordinate
          return rowMap[yKey].sort((itemA, itemB) => itemA.x - itemB.x).map(item => item.text);
        });

      // Step 3: Filter rows to match the daily milk data structure
      const validDataRows = sortedRows.filter(row => {
        // A valid daily record row must contain exactly 7 columns
        // Column 0 must match the date pattern (DD-MM-YYYY)
        const datePattern = /^\d{2}-\d{2}-\d{4}$/;
        return row.length === 7 && datePattern.test(row[0]);
      });

      allExtractedRows.push(...validDataRows);
    }

    // Step 4: Map sorted arrays to clean database objects
    const finalReportData = allExtractedRows.map(row => {
      return {
        date: row[0],
        shift: row[1],
        liters: parseFloat(row[2]),
        fat: parseFloat(row[3]),
        snf: parseFloat(row[4]),
        rate: parseFloat(row[5]),
        amount: parseFloat(row[6])
      };
    });

    console.log("Successfully Imported Milk Records:", finalReportData);
    // Trigger your application database save operation here
  };

  reader.readAsArrayBuffer(fileFile);
}
```

---

### 3. How This Code Solves the Shifting Problem

- **Eliminates Text Order Errors:** The code ignores the sequence in which the text layer was generated by the Amul software.
- **Forces Spatial Realignment:** Sorting by `item.x` guarantees that the Liter value always populates index `2` and the Fat value always populates index `3`. This directly corrects instances where numbers appear combined or swapped in the raw file stream.
- **Automated Clean Up:** The regular expression filter (`/^\d{2}-\d{2}-\d{4}$/`) completely discards headers, names, and blank spacer lines automatically. It keeps only the functional data rows.

**User**: Also app can validate value of each column?

**Gemini**: Yes. The application can validate every column automatically before saving the data to the database. This prevents bad data entry caused by parsing errors or corrupted PDF files.

---

## 3 Levels of Data Validation

### 1. Mathematical Consistency Check

Every single row must satisfy the exact physical rule of milk sales billing. The application calculates the expected amount using this formula:

$$
\text{Calculated Amount} = \text{Liters} \times \text{Rate}
$$

If the difference between the calculated amount and the printed report amount is greater than 0.05 (5 paise tolerance for rounding), the application flags the row as an error.

### 2. Biological Boundaries (Cow Milk)

The application blocks unrealistic values based on standard biological limits for cow milk:

- **Fat Limits:** Must be between **3.0%** and **6.0%**.
- **SNF Limits:** Must be between **8.0%** and **10.0%**.
- **Volume Limits:** Liters must be greater than **0** and less than a reasonable maximum per shift (e.g., **100** liters).

### 3. Total Accumulation Match

Before finalizing the import, the application sums up all individual row values and compares them to the printed "Total" row at the bottom of the PDF report:

$$
\sum \text{Row Liters} = \text{Total Liters printed}
$$

$$
\sum \text{Row Amount} = \text{Total Amount printed}
$$

---

## JavaScript Validation Code

Integrate this validation logic directly into the local parsing script:

```javascript
function validateMilkRecord(record) {
  // Check 1: Ensure all values are actual numbers
  if (isNaN(record.liters) || isNaN(record.fat) || isNaN(record.snf) || isNaN(record.rate) || isNaN(record.amount)) {
    return { isValid: false, error: "Row contains invalid or missing numbers." };
  }

  // Check 2: Verify biological limits for cow milk
  if (record.liters <= 0 || record.liters > 100) {
    return { isValid: false, error: `Unrealistic milk volume: ${record.liters} L` };
  }
  if (record.fat < 3.0 || record.fat > 6.0) {
    return { isValid: false, error: `Fat value out of range: ${record.fat}%` };
  }
  if (record.snf < 8.0 || record.snf > 10.0) {
    return { isValid: false, error: `SNF value out of range: ${record.snf}%` };
  }

  // Check 3: Mathematical verification (Liters * Rate = Amount)
  const expectedAmount = record.liters * record.rate;
  const tolerance = 0.05; // 5 paise rounding tolerance
  if (Math.abs(expectedAmount - record.amount) > tolerance) {
    return { 
      isValid: false, 
      error: `Math mismatch. Math says ${expectedAmount.toFixed(2)}, Report says ${record.amount}` 
    };
  }

  return { isValid: true };
}

// How to use inside your main parsing loop:
const runningLog = [];
let totalCalculatedLiters = 0;
let totalCalculatedAmount = 0;

finalReportData.forEach((row, index) => {
  const status = validateMilkRecord(row);
  
  if (!status.isValid) {
    console.error(`Error at row ${index + 1} (Date: ${row.date}): ${status.error}`);
    // Stop import process or flag row for user review
  } else {
    totalCalculatedLiters += row.liters;
    totalCalculatedAmount += row.amount;
    runningLog.push(row);
  }
});

// Finally, compare totalCalculatedLiters and totalCalculatedAmount with the PDF summary row values.
```

**User**: Also for buffalo milk and volume validation is not that simple.

**Gemini**:

## Dynamic Biological Boundaries

Milk validation cannot use a single static rule because cow milk and buffalo milk have distinct biological properties. The application must read the milk type column from the report and apply conditional logic.

### 1. Buffalo Milk Biological Limits

- **Fat Range:** 5.5% to 12.0%. Buffalo milk possesses a significantly higher lipid content than cow milk.
- **SNF Range:** 8.5% to 11.0%. The solids-not-fat content is structurally higher due to elevated protein and lactose levels.

### 2. Cow Milk Biological Limits

- **Fat Range:** 3.0% to 5.5%.
- **SNF Range:** 8.0% to 9.5%.

---

## Why Volume Validation is Complex

A hardcoded maximum volume limit (like 100 liters) is an ineffective validation constraint for two operational reasons:

### 1. Aggregate Herd Delivery

The report tracks the total milk delivered under a single farmer identification number, not the output of a single animal. The total volume fluctuates based on herd size, seasonal calving cycles, and feed changes.

### 2. Multi-Pouring Shifts

Farmers often split a single shift delivery into multiple separate cans or batches. \[cite\_start\]The raw data from the June 14, 2026 report confirms this: the evening shift contains two separate entries of 11.25 liters and 13.48 liters\[cite: 5\]. A validation system that expects exactly one entry per shift or restricts individual entries based on strict absolute minimums will fail.

---

## Technical Solution: Statistical Validation Logic

To resolve this, replace static boundaries with dynamic hardware and historical data boundaries.

```javascript
// Dynamic Threshold Configuration
const VALIDATION_RULES = {
  'C': { minFat: 3.0, maxFat: 5.5, minSnf: 8.0, maxSnf: 9.5 },
  'B': { minFat: 5.5, maxFat: 12.0, minSnf: 8.5, maxSnf: 11.0 }
};

function advancedValidation(record, historicalAverageVolume) {
  // 1. Identify Milk Type Rules
  const type = record.milkType || 'C'; // Default to Cow if unspecified
  const rules = VALIDATION_RULES[type];

  // 2. Validate Component Metrics
  if (record.fat < rules.minFat || record.fat > rules.maxFat) {
    return { isValid: false, reason: `Invalid Fat for Type ${type}: ${record.fat}%` };
  }
  if (record.snf < rules.minSnf || record.snf > rules.maxSnf) {
    return { isValid: false, reason: `Invalid SNF for Type ${type}: ${record.snf}%` };
  }

  // 3. Dynamic Volume Validation (Rolling Average Method)
  // Rejects data if it deviates by more than 50% from the 30-day historical average
  const maxAllowedVolume = historicalAverageVolume * 1.5;
  if (record.liters <= 0 || record.liters > maxAllowedVolume) {
    return { isValid: false, isWarning: true, reason: `Volume anomaly: ${record.liters}L deviates from average.` };
  }

  return { isValid: true };
}
```

### Handling Anomalies

When a volume anomaly occurs (e.g., buying a new cow increases the herd size immediately), the application must not crash or permanently block the import. Instead, the UI must display a validation warning box allowing the user to manually verify and override the flag.

---

Do you want to store separate historical volume averages for the morning and evening shifts to make the dynamic volume tracking more accurate?

**User**: Write a business rules and validation rules and biological reality for this particular feature.

**Gemini**:

## Business Rules

Business rules define how the application operates. They govern data ownership, workflows, and user control.

- **The Ledger Rule:** The uploaded PDF is the financial source of truth. The application must overwrite or merge local data to match the official society records exactly.
- \[cite\_start\]**Multi-Pour Shift Allowance:** The application must allow multiple data entries for the same date and shift\[cite: 5\]. \[cite\_start\]Farmers sometimes divide one shift delivery into multiple cans\[cite: 5\]. \[cite\_start\]The system must treat each row as a separate transaction rather than overwriting previous entries\[cite: 5\].
- \[cite\_start\]**Duplicate Prevention:** The application identifies a duplicate only if the **Date**, **Shift**, **Liters**, **Fat**, and **SNF** are identical to an existing database record\[cite: 3, 5\].
- **User Override Power:** The application acts as a warning system, not a hard barrier. If data looks unusual but matches the PDF, the user must have the power to force-approve the import.

---

## Validation Rules

Validation rules are programmatic checks. They ensure data accuracy during the parsing process before saving to the database.

### 1. Structure and Data Type Validation

- \[cite\_start\]The Date column must conform to `DD-MM-YYYY` format\[cite: 3, 5\].
- \[cite\_start\]The Shift column must only accept `M` (Morning) or `E` (Evening)\[cite: 3, 5\].
- \[cite\_start\]The Milk Type column must only accept `C` (Cow) or `B` (Buffalo)\[cite: 1\].
- \[cite\_start\]Liters, Fat, SNF, Rate, and Amount must be positive floating-point numbers\[cite: 3, 5\].

### 2. Mathematical Integrity Validation

The application must execute two mathematical checks:

**Row-Level Math:**

$$
\text{Calculated Amount} = \text{Liters} \times \text{Rate}
$$

\[cite\_start\]The calculated amount must match the printed row amount\[cite: 3, 5\]. A maximum tolerance of 0.05 INR is allowed for rounding variations.

**File-Level Total Math:**

$$
\sum \text{All Row Volumes} = \text{Total Liters in PDF Summary}
$$

$$
\sum \text{All Row Payments} = \text{Total Amount in PDF Summary}
$$

\[cite\_start\]The total sum of all parsed rows must equal the summary values printed at the bottom of the PDF report\[cite: 2, 3, 5, 6\].

---

## Biological Reality

Biological reality defines the limits set by nature. These rules detect text parsing errors or fraudulent data alteration.

| Metric | \[cite\_start\]Cow Milk Reality (`C`) \[cite: 1\] | Buffalo Milk Reality (`B`) |
| --- | --- | --- |
| **Minimum Fat** | \[cite\_start\]3.0% \[cite: 2, 5\] | 5.5% |
| **Maximum Fat** | \[cite\_start\]5.5% \[cite: 3\] | 12.0% |
| **Minimum SNF** | \[cite\_start\]8.0% \[cite: 2\] | 8.5% |
| **Maximum SNF** | \[cite\_start\]9.5% \[cite: 3, 5\] | 11.0% |

### Volume and Shift Dynamics

- **Herd Level Volume:** Volume limits cannot be fixed per cow. The data reflects the entire herd output, not individual animals.
- **Shift Asymmetry:** Morning milk volume is typically higher than evening milk volume. This happens because the time interval between the evening milking and morning milking is longer.
- **Dynamic Threshold Check:** The application must calculate a rolling 30-day average volume for the morning shift and evening shift separately. The system should flag a warning if a new delivery deviates by more than 50% from that specific shift average.

**User**: Define complete process start to finish.

**Gemini**:

### Phase 1: File Selection and Ingestion

- **Trigger:** The user clicks the "Upload Report" button within the application user interface.
- **Action:** The user selects a digital PDF milk report downloaded from the Amul Farmers App\[cite: 1\].
- **Execution:** The local JavaScript `FileReader` API reads the file directly on the mobile device as an `ArrayBuffer` blob.

---

### Phase 2: Coordinate Extraction

- **Engine Initialization:** The application passes the binary data blob into the local client-side `PDF.js` engine.
- **Data Retrieval:** The code loops through the document pages and calls the `page.getTextContent()` method.
- **Spatial Mapping:** The library extracts every text fragment along with its precise geometric coordinates ($X$ and $Y$ positions) via the item `transform` matrix.

---

### Phase 3: Spatial Reconstruction (Data Parsing)

- **Vertical Row Grouping:** The algorithm groups individual text objects into row arrays based on matching or near-matching $Y$-axis coordinates. A 3-pixel tolerance window accounts for minor alignment deviations.
- **Horizontal Column Sorting:** The algorithm sorts the items within each row from left to right based on their $X$-axis coordinates. This corrects structural column displacement errors present in the raw text stream\[cite: 3\].
- **Row Extraction Filter:** A Regular Expression (`/^\d{2}-\d{2}-\d{4}$/`) evaluates the first element of each sorted array\[cite: 2, 3\]. The system keeps rows that match this date pattern and deletes metadata headers, titles, and spacer blocks\[cite: 2, 3\].

---

### Phase 4: Multi-Tier Data Validation

- **Structural Validation:** The application verifies that the parsed row contains exactly seven distinct columns and that the shift column contains only `M` or `E`\[cite: 2, 3\].
- **Biological Validation:** The application identifies the milk type indicator (`C` or `B`)\[cite: 1\]. It applies conditional boundary logic to ensure the recorded Fat and SNF metrics fall within natural biological parameters for that specific animal type\[cite: 2, 3\].
- **Mathematical Validation:** The system multiplies the extracted `Liters` value by the `Rate` value for each row\[cite: 2, 3\]. The calculated total must match the printed `Amount` value within a strict 0.05 INR rounding tolerance\[cite: 2, 3\].
- **Reconciliation Check:** The system sums up all valid parsed rows and cross-checks the total volume and total payment against the official "Total" row values printed at the bottom of the report\[cite: 2, 3\].

---

### Phase 5: Database Persistence

- **Duplicate Detection:** The database runs a query to check for existing records matching the exact **Date**, **Shift**, **Liters**, **Fat**, and **SNF** fields to prevent double-entry\[cite: 3\].
- **Multi-Pour Handling:** If the date and shift match an existing record but the volume is different, the system treats it as a legitimate split-can delivery and creates a separate entry.
- **Commit:** The system commits the clean, validated objects directly to the local device database storage.
- **UI Feedback:** The interface displays a summary showing total records imported successfully, along with warning prompts for any anomalous data rows flagged during parsing.

---

Do you want to build a user interface screen that displays the flagged validation errors visually before committing the clean data to the database?

**User**: Yes, build detailed user interface screen specifications.

**Gemini**:

# UI Specification: Report Import Review Screen (અહેવાલ સમીક્ષા સ્ક્રીન)

This screen serves as the intermediary checkpoint after the local PDF parsing engine completes extraction and before any data is written to the local database.

---

## 1. Top Header & Reconciliation Summary Card

This component displays the overall health of the imported file by comparing extracted cumulative totals against the file summary row\[cite: 2, 3\].

### Visual Elements

- **Screen Title:** "Review Milk Report" (દૂધ અહેવાલ સમીક્ષા)
- **Metadata Line:** Displays the source file name (e.g., `DateWiseReport_6_2026.pdf`) and the total number of parsed rows\[cite: 3\].
- **Reconciliation Widget:** A comparison block arranged as a 2x2 grid:

| Metric | Parsed Sum | PDF Printed Total | Status Indicator |
| --- | --- | --- | --- |
| **Total Liters** | 1574.82 L\[cite: 3\] | 1574.82 L\[cite: 3\] | green Check (Match) |
| **Total Amount** | ₹56,242.08\[cite: 3\] | ₹56,242.08\[cite: 3\] | green Check (Match) |

### Functional Logic

- If the **Parsed Sum** matches the **PDF Printed Total**, the card background turns light green\[cite: 2, 3\].
- If there is a mismatch (outside the 0.05 INR rounding tolerance), the card background turns light red, displaying an explicit error message: *"Total mismatch. Text layer extraction failure suspected."*\[cite: 2, 3\]

---

## 2. Status Tab Navigation

A two-tab horizontal toggle bar separates clean data from rows requiring immediate human review.

- **Tab 1: Action Required (ધ્યાન આપવાની જરૂર છે)** `[Count]`
  - Displays rows that failed biological parameters, mathematical checks, or triggered dynamic volume warnings\[cite: 2, 3\].
- **Tab 2: Ready to Import (સેવ કરવા માટે તૈયાર)** `[Count]`
  - Displays perfectly validated rows\[cite: 2, 3\]. Users can click this tab to skim clean entries before submitting.

---

## 3. Dynamic Data Row Components

Each parsed line item is rendered as an expandable interactive card.

### Standard Data Layout

The row displays data fields horizontally across the screen width: `[Date] | [Shift] | [Liters] | [Fat / SNF] | [Amount]`\[cite: 2, 3\]

- **Visual Example (Clean Row):** `15-06-2026 | સવાર (M) | 29.80 L | 3.6% / 8.70% | ₹1,037.93`\[cite: 3\]

### Interactive Error State Layout

When a validation rule is violated, the row expands automatically, highlighting the faulty parameter in red and rendering an inline warning block.

```
[ ! ] 14-06-2026 | સાંજ (E) | 11.25 L | 3.7% / 8.60% | ₹394.65
------------------------------------------------------------------
⚠️ Alert: Dynamic Volume Anomaly Detected
   "Historical average for Evening Shift is 25.41 L. This entry 
   is 55% lower than normal."

[ Edit Data ]   [ Ignore & Approve (મંજૂર કરો) ]
```

*(Note: This specific split-pour entry template handles configurations like June 14, where multiple evening entries exist without blocking the app flow\[cite: 3\].)*

### Interactive Action Options per Row

- **Edit Data Button:** Opens an inline input sheet allowing the user to manually correct numbers if a parsing shift error occurred.
- **Ignore & Approve Checkbox:** Exclusively active for biological warnings or volume anomalies. Checking this manually flags the row as `Force-Approved` by the user, moving it to the "Ready to Import" queue. It remains locked out for critical math failures ($L \times R \neq A$) until corrected\[cite: 2, 3\].

---

## 4. Multi-Pour Visual Grouping Widget

When multiple entries exist for the identical Date and Shift (e.g., June 14, 2026 Evening Shift deliveries of 11.25 L and 13.48 L), the UI automatically nests them together\[cite: 3\].

```
▼ 14-06-2026 - સાંજ (E) [Split Delivery Total: 24.73 L]
  ├── Pour 1: 11.25 L | 3.7% Fat | ₹394.65[cite: 3]
  └── Pour 2: 13.48 L | 3.7% Fat | ₹474.50[cite: 3]
```

- **UX Purpose:** Grouping prevents the user from confusing multi-pour records with unintentional system duplicates.

---

## 5. Bottom Fixed Sticky Action Bar

The final transaction control interface remains fixed at the bottom of the viewport.

- **Cancel Button (રદ કરો):** Wipes the local cache memory and returns the user to the main dashboard without writing to storage.
- **Confirm & Save Button (ડેટા સેવ કરો):**
  - **Disabled State:** Active if any rows remain in the "Action Required" tab with unaddressed critical mathematical errors.
  - **Active State:** Triggers when all rows are either clean or user-overridden. Clicking this executes the database insertion script, logs the entries, and opens a success confirmation window: *"Successfully imported transactions into Dairy Sathi database."*

**User**: Report upload mechanism and ui and ux .

**Gemini**:

## Report Upload Mechanism

The upload mechanism processes data completely on the user's local device to maintain offline capability.

```
[User Selects PDF File] 
          │
          ▼
[FileReader API reads ArrayBuffer]
          │
          ▼
[PDF.js Extraction Worker Thread]
          │
          ▼
[Spatial Sorting & Validation Logic]
          │
          ▼
[State Router: Review UI or Immediate Success]
```

### Step 1: File Ingestion

- The user interacts with a standard HTML file input element configured strictly for PDF files (`accept=".pdf"`).
- The application captures the file object directly from the native device storage picker.

### Step 2: In-Memory Binary Conversion

- A local JavaScript `FileReader` object initiates an asynchronous read operation.
- The system converts the raw file data into an `ArrayBuffer` structure.
- This data stays in volatile device memory and never uploads to an external server.

### Step 3: Local Thread Worker Processing

- The application passes the binary data to a isolated `PDF.js` background web worker thread.
- The worker extracts the raw text objects along with their physical screen coordinates.
- Running this process inside a background thread prevents the primary user interface from freezing during large file parsing operations.

---

## User Interface (UI) Architecture

The feature uses three distinct UI states to guide the user through the process cleanly.

### State 1: The Upload Zone (Dashboard Entry)

- **Visual Form:** A prominent square container with a dashed border occupying the top third of the screen.
- **Core Icon:** A simple centralized upward arrow icon labeled "Upload Amul PDF Report".
- **Alternative Trigger:** A secondary flat button labeled "Browse Files" for devices that do not support standard drag-and-drop interactions.

### State 2: The Parsing Progress State

- **Visual Form:** A full-screen overlay component that dims the background application layer.
- **Progress Animation:** A circular loading bar that tracks completion percentages dynamically.
- **Status Text Indicator:** A line of text showing the current internal phase: *"Reading file..."* followed by *"Verifying calculation math..."*

### State 3: The Interactive Review Sheet

- **Visual Form:** A structured list layout displaying every extracted row item sequentially.
- **Card Design:** Every individual milk pour entry is contained inside a separate card box utilizing color-coded status elements:
  - **Green Border:** Clean data rows that pass all mathematical and biological validation parameters.
  - **Amber Border:** Rows triggering safety warnings, such as dynamic volume variations or split-pour entries.
  - **Red Border:** Rows containing invalid data types or critical mathematical errors.

---

## User Experience (UX) Flow & Interaction Design

```
                     ┌───────────────────────────┐
                     │   User Uploads PDF File   │
                     └─────────────┬─────────────┘
                                   │
                                   ▼
                     ┌───────────────────────────┐
                     │   Background Parsing &    │
                     │    Multi-Tier Validation  │
                     └─────────────┬─────────────┘
                                   │
            ┌──────────────────────┴──────────────────────┐
            ▼                                             ▼
   [Critical Failures Exist]                      [All Rows Valid]
            │                                             │
            ▼                                             ▼
┌───────────────────────┐                       ┌───────────────────┐
│ Display Review Screen │                       │ Auto-Commit Rows  │
│  Highlight Red/Amber  │                       │    to Database    │
└───────────┬───────────┘                       └─────────┬─────────└
            │                                             │
            ▼                                             ▼
┌───────────────────────┐                       ┌───────────────────┐
│ User Resolves/Approves│                       │  Show Success UI  │
│  Data via UI Toggles  │                       │   with Summary    │
└───────────┬───────────┘                       └───────────────────┘
            │                                             │
            └───────────────────►─────────────────────────┘
```

### Scenario A: Flawless Execution Path

1. \[cite\_start\]The user selects a valid report file, like the July 2026 data sheet\[cite: 2\].
2. \[cite\_start\]The parsing engine processes the text coordinates and successfully validates the total printed sum of ₹19,485.80\[cite: 2, 3\].
3. The system bypasses the interactive review screen entirely to save time.
4. The system updates the local database directly and presents a final success notification banner.

### Scenario B: Handling Data Warnings and Split Pours

1. \[cite\_start\]The user uploads the June 2026 report file\[cite: 4\].
2. \[cite\_start\]The parsing engine detects two separate entries for the evening shift on June 14, 2026 (11.25 Liters and 13.48 Liters)\[cite: 5\].
3. The application intercepts the process and routes the user directly to the Interactive Review Sheet.
4. The system displays the specific entries clearly under a dedicated warning section so the user can double-check the values before saving.

---

## Screen Text & Dialogue Examples

### 1. Verification Loading Screen

- **English Text:** "Dairy Sathi is reading your Amul report. Please keep this application open."
- **Gujarati Spoken Dialogue:** "ડેરી સાથી તમારો અમૂલનો રિપોર્ટ વાંચી રહ્યો છે. કૃપા કરીને એપ બંધ ન કરતા."

### 2. Double-Pour Shift Warning Card

- **English Text:** "Multiple milk deliveries detected for the same shift. Please confirm if this matches your receipt paper."
- **Gujarati Spoken Dialogue:** "એક જ ટાઈમમાં બે વાર દૂધ ભરેલું દેખાય છે. તમારા દૂધની પહોંચ સાથે ચેક કરી લો."

### 3. Critical Mathematical Mismatch Alert

- **English Text:** "Error: The calculated amount does not match the printed total. Please use the edit button to adjust the values manually."
- **Gujarati Spoken Dialogue:** "ભૂલ છે: ગણતરી કરેલી રકમ રિપોર્ટ સાથે મેચ થતી નથી. સુધારવા માટે એડિટ બટન દબાવો."

**User**: Navigation route, from where I can access this feature?

**Gemini**:

## Navigation Entry Points

This feature must be highly accessible from the main screens of the **Dairy Sathi** application to minimize taps for the user.

---

### Route 1: The Primary Dashboard Access (Fastest Path)

Place a direct action button on the main landing screen. This serves as the everyday shortcut when a new monthly or weekly report arrives.

- **Path:** Open App → **Home Dashboard** → **Quick Actions Section** → **"Upload Amul Report" Button**
- **UI Label (English):** "Sync Amul Data"
- **UI Label (Gujarati Spoken Text):** "અમૂલ રિપોર્ટ અપલોડ કરો"

---

### Route 2: The Ledger Module Access (Contextual Path)

Place an import option inside the historical milk log screen. This allows users to import data while reviewing past records.

- **Path:** Open App → **Main Navigation Menu** → **Milk Records (દૂધના રેકોર્ડ)** → **Top-Right Option Icon (⋮)** → **"Import PDF Report"**

---

## Screen Architecture Flow

```
[Home Dashboard] ────► [Milk Records Screen]
       │                        │
       ▼ (Tap Upload)           ▼ (Tap Import)
       │                        │
       └───────────┬────────────┘
                   │
                   ▼
         [File Picker Intent]
                   │
                   ▼
       [Parsing Progress Overlay]
                   │
                   ▼
       [Report Import Review Screen]
```

---

## UX Recommendations for Access

- **Visual Distinction:** The "Sync Amul Data" button on the dashboard should use a unique icon (like a document page with a refresh or sync arrow) to separate it from manual cattle data entry forms.
- **Empty State Trigger:** If the application database contains zero entries for the current month, the **Milk Records** screen should display a large helper card stating: *"No entries found. Tap here to upload your Amul PDF report."* (આ મહિનાનો કોઈ રેકોર્ડ નથી. રિપોર્ટ અપલોડ કરવા અહીં ટચ કરો.)

**User**: Remove router 1 and include add report feature into main milk record quick action path.

**Gemini**:

## Updated Navigation Route

The standalone dashboard shortcut button is removed. The report upload feature is now integrated directly into the primary Milk Records workflow.

### The Consolidated Entry Path

- Open the application.
- Open the **Main Navigation Menu** and select **Milk Records**.
- Tap the **Quick Action Button** (the plus `+` icon) located on the screen.
- Select **Upload Amul Report** from the pop-up options.

---

## Milk Records Screen User Interface Changes

### The Quick Action Menu

When the user clicks the action button inside the Milk Records screen, a menu opens from the bottom. It presents two choices:

- **Manual Entry (હાથેથી નોંધ કરો):** For entering a single shift record manually.
- **Upload PDF Report (રિપોર્ટ અપલોડ કરો):** For automatic data extraction from an Amul PDF file.

### The Empty State Trigger

If the database contains no records for the selected month, the screen layout changes. The screen hides the blank table and displays a large central button: **"Upload Amul PDF Report to Start."**

---

## Updated Screen Architecture Flow

```
[Home Dashboard]
       │
       ▼ (Select Menu)
[Milk Records Screen]
       │
       ▼ (Tap Quick Action +)
[Action Menu: Upload Amul Report]
       │
       ▼
[File Picker Intent]
       │
       ▼
[Parsing Progress Overlay]
       │
       ▼
[Report Import Review Screen]
```

**User**: Remove route of quick action button.

**Gemini**:

## Final Navigation Route

The floating quick action button (`+`) is removed from the Milk Records screen layout. The upload feature is now placed directly into the top header navigation bar as a primary action item.

### The Header Entry Path

- Open the application.
- Open the **Main Navigation Menu** and select **Milk Records**.
- Tap the **Import Report** icon button located in the top-right corner of the screen header bar.

---

## Screen Layout Modifications

### 1. Top Header Bar Configuration

The screen header uses a fixed horizontal layout:

- **Left Side:** Back arrow navigation button and Screen Title: "Milk Records" (દૂધના રેકોર્ડ).
- **Right Side:** An explicit Document Upload icon button. Tapping this icon launches the local file picker immediately.

### 2. The Persistent Empty State View

If the application contains zero database entries for the selected calendar month, the data table is hidden. The center of the screen displays a dedicated container:

```
┌────────────────────────────────────────────────────────┐
│                                                        │
│                     [ Document Icon ]                  │
│                                                        │
│                  No Records For This Month             │
│            (આ મહિનાનો કોઈ દૂધનો રેકોર્ડ નથી)           │
│                                                        │
│             [ Button: Upload Amul PDF Report ]         │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## Updated Screen Architecture Flow

```
[Home Dashboard]
       │
       ▼ (Select Menu)
[Milk Records Screen] ───► (If empty) ───► [Center Upload Button]
       │                                            │
       ▼ (Tap Top-Right Header Icon)                │
       │                                            │
       └───────────────────┬────────────────────────┘
                           │
                           ▼
                  [File Picker Intent]
                           │
                           ▼
               [Parsing Progress Overlay]
                           │
                           ▼
             [Report Import Review Screen]
```

---

Should the top-right header icon button remain visible when the screen switches to the empty state layout, or should the center button be the only upload option available?

**User**: There's a form record milk is present in app ? Read all sources and find out.

**Gemini**: Yes. The Dairy Sathi application design contains a manual milk record entry feature. It works as a core component alongside the automated PDF import tool.

The entry feature tracks these specific data points:

- Date
- Milk Shift (Morning or Evening)
- Total Liters
- Fat Percentage
- SNF Percentage
- Rate per Liter
- Total Amount

**User**: What is navigation and ui page navigation paths and entry points?

**Gemini**:

## Navigation

Navigation is the system that allows a user to move between different screens and sections inside an application. It connects separate pages so a user can complete a task.

- **Cause:** A user needs to use a specific feature or view data.
- **Effect:** The navigation system provides the structure for the user to travel to that location.

---

## Entry Points

An entry point is the exact visual element a user clicks or taps to start a journey or open a specific feature. It is the gate or entrance to a workflow.

- **Definition:** The starting mechanism located on a user interface screen.
- **Common Examples:**
  - A prominent button on the main dashboard.
  - An icon button located in the top header bar.
  - A text link inside a side menu list.
  - A floating action button at the bottom of a screen.

---

## UI Page Navigation Paths

A navigation path is the exact sequence of screens a user must pass through from the start to the end of a task. It maps out the turn-by-turn route within the application.

- **Structure:** It describes the movement from `Screen A` to `Screen B` to `Screen C`.
- **Example Path:** 1. User stands on the **Home Dashboard**. 2. User clicks the side menu and selects **Milk Records** (Entry Point). 3. The application opens the **Milk Records Screen** (Step 1). 4. User clicks the document icon in the top right corner (Step 2). 5. The application opens the **Report Import Review Screen** (Step 3).

---

## Concept Comparison

| Concept | Functional Meaning | Physical Analogy |
| --- | --- | --- |
| **Navigation** | The entire system of movement in the app. | The network of roads in a city. |
| **Entry Point** | The specific button or icon that starts a journey. | The highway entrance ramp. |
| **Navigation Path** | The exact order of screens a user visits. | The specific turns taken to reach a house. |

**User**: Hi now you are in my app project directory. Read all sources and build your context.

**Gemini**:

# DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Module Code:** MILK-PDF-IMP
**Module Title:** Automated Coordinate-Based PDF Report Ingestion & Validation Framework
**Ecosystem Layer:** Core Operational Client Modules / Financial Ledger Pipelines
**Target Architecture Baseline:** Hybrid Offline-First Progressive Web Application (React 19, Vite 6+, Dexie.js 4.0+, Tailwind CSS 4.0+) & Native Android Sandbox Container
**Schema Architecture Reference:** Version Baseline v3.4.0 (Extended from v3.2.0 Core Baseline)
**Constraint Configuration:** JavaScript Bundle Size Limitations: **EXPLICITLY DISABLED** (Heavy Client Edge Computation Paradigm)
**Document Status:** Approved Production Baseline Blueprint

---

## 1. Executive Summary & Architectural Paradigm

The `MILK-PDF-IMP` module extends the core capabilities of Dairy Sathi's decentralized, offline-first execution architecture. Small and medium dairy farmers across rural Gujarat routinely interact with automated printed or digital PDF summary ledgers generated by local collection societies (e.g., Amul cooperative collection points). Manually keying twice-daily pour metrics introduces systemic human typing friction, calculations mistakes, and compromises referential data integrity.

This specification outlines the technical infrastructure required to execute complete local client-side parsing, coordinate extraction, multi-tier biological validation, and transaction ledger synchronization for these multi-page structural documents.

By eliminating bundle size limitations for this module, the application leverages full device processing capabilities, executing intensive text extraction pipelines completely client-side via multi-threaded execution sandboxes. This preserves the absolute zero-cost runtime commitment of the system by offloading what would traditional be heavy cloud-based document OCR operations onto the local client engine. It maintains complete operational availability even when completely cut off from 2G/3G connectivity within isolated farm environments.

---

## 2. Local Coordinate-Based PDF Parser Engine Specification

### 2.1 The Underlying PDF Structure Anomaly

Traditional sequential string reading utilities fail when processing structural tabular records generated by cooperative accounting applications. These files are built natively via vector canvas rendering paths, meaning individual text characters or fragment blocks are often written into the document binary out of sequential parsing order.

While a visual PDF viewer places elements correctly using hidden absolute positions, standard programmatic readers parsing the file sequentially encounter column shifts, missing layout alignments, or text fragments that appear swapped or jumbled together.

### 2.2 Vector Geometry Transformation Matrix Mapping

To resolve alignment shifts without server-side computational dependencies, the local ingestion system handles parsing geometrically. The application uses a local client-side instantiation of the `PDF.js` binary distribution run natively in an isolated multi-threaded web worker sandbox (`pdf.worker.js`).

Every parsed text token returned by the extraction pipeline is treated as a discrete geometric object bound to the page layout grid system. The engine monitors structural layout placement metrics derived directly from the geometric text properties:

$$
\text{transform} = [a, b, c, d, e, f]
$$

Where:

- $a, b, c, d$: Represents scaling, skewing, and vector rotational adjustments.
- $e$: Represents the precise horizontal start coordinate ($X$-axis grid alignment) on the layout canvas. This serves as the defining criterion for mapping the data token to its correct database column target.
- $f$: Represents the precise vertical start coordinate ($Y$-axis grid alignment) on the layout canvas. This serves as the defining criterion for grouping independent tokens into a singular transaction row.

### 2.3 Comprehensive Extraction Pipeline Algorithm

When an array buffer data stream is passed to the engine, it performs the following mathematical grouping and layout reconstruction sequence:

```javascript
// High-Fidelity Client-Side Parser Core (Independent Worker Thread Execution)
export async function executeLocalPdfExtraction(binaryBuffer) {
  const loadingTask = pdfjsLib.getDocument({ data: binaryBuffer });
  const docInstance = await loadingTask.promise;
  const structuredRowsCollection = [];
  
  const Y_TOLERANCE_PX = 3.0; // Captures physical micro-alignments in vector printing

  for (let pageIdx = 1; pageIdx <= docInstance.numPages; pageIdx++) {
    const pageInstance = await docInstance.getPage(pageIdx);
    const textSnapshot = await pageInstance.getTextContent();
    const coordinateRowGrid = {};

    for (const itemToken of textSnapshot.items) {
      const parsedTextString = itemToken.str.trim();
      if (!parsedTextString) continue;

      const coordinateX = itemToken.transform[4];
      const coordinateY = itemToken.transform[5];

      // Identify vertical alignment rows utilizing proximity calculations
      let matchingVerticalKey = Object.keys(coordinateRowGrid).find(
        (registeredY) => Math.abs(parseFloat(registeredY) - coordinateY) <= Y_TOLERANCE_PX
      );

      if (!matchingVerticalKey) {
        matchingVerticalKey = coordinateY.toString();
        coordinateRowGrid[matchingVerticalKey] = [];
      }

      coordinateRowGrid[matchingVerticalKey].push({
        payloadText: parsedTextString,
        xPos: coordinateX
      });
    }

    // Sort rows from top to bottom (PDF canvas Y increases vertically upward)
    const sortedVerticalKeys = Object.keys(coordinateRowGrid).sort(
      (alpha, beta) => parseFloat(beta) - parseFloat(alpha)
    );

    for (const verticalYKey of sortedVerticalKeys) {
      // Sort individual row column elements strictly from left to right (X ascending)
      const sortedHorizontalRowElements = coordinateRowGrid[verticalYKey]
        .sort((elementA, elementB) => elementA.xPos - elementB.xPos)
        .map((element) => element.payloadText);

      structuredRowsCollection.push(sortedHorizontalRowElements);
    }
  }
  
  return structuralRowRefinementFilter(structuredRowsCollection);
}
```

---

## 3. Multi-Tier Multi-Tenant Validation Framework

The extracted data payload passes through a strict validation matrix before it is allowed to interact with the device database storage layers. This four-layer integrity check guarantees the system catches file transcription glitches or structural document failures automatically.

```
       [Raw Parsed Rows Array]
                  │
                  ▼
   ┌──────────────────────────────┐
   │ TIER 1: Structural Filter    │ -> Drops headers/footers via regex tracking
   └──────────────┬───────────────┘
                  │
                  ▼
   ┌──────────────────────────────┐
   │ TIER 2: Biological Checks    │ -> Validates Fat/SNF windows per animal type
   └──────────────┬───────────────┘
                  │
                  ▼
   ┌──────────────────────────────┐
   │ TIER 3: Row Math Audit       │ -> Confirms: Volume × Rate = Gross Amount
   └──────────────┬───────────────┘
                  │
                  ▼
   ┌──────────────────────────────┐
   │ TIER 4: Cumulative Audit     │ -> Reconciles parsed totals against PDF summary
   └──────────────────────────────┘
```

### 3.1 Tier 1: Structural & Alphanumeric Typing Assertions

- **Date Mapping Validation:** The data row index `[0]` must conform to a strict regular expression validation pattern matching target date layouts: `^\d{2}-\d{2}-\d{4}$`. Rows that fail this parsing test (such as headers, cooperative names, metadata summaries, or structural breaks) are stripped out immediately.
- **Shift Enum Validation:** The index `[1]` must resolve to a valid single character matching either `M` (Morning shift) or `E` (Evening shift).
- **Metric Positivity Checks:** Numerical indexes representing volume, fat, SNF, unit rate, and final totals must be real, positive floating-point structures greater than zero.

### 3.2 Tier 2: Dynamic Biological Boundary Protocols

Milk content values are validated against strict biological rules to detect layout shifting errors or document template variations. The system reads the document header to identify the herd composition, checking values against dynamic verification parameters:

```javascript
const BIOLOGICAL_REGISTRY_CONSTRAINTS = {
  'C': { label: 'Cow', fatFloor: 3.0, fatCeiling: 5.5, snfFloor: 8.0, snfCeiling: 9.5 },
  'B': { label: 'Buffalo', fatFloor: 5.5, fatCeiling: 12.0, snfFloor: 8.5, snfCeiling: 11.0 }
};
```

If an entry falls outside these boundary check ranges, the row is marked with an operational alert flag. This preserves the transaction history while prompting the farmer to review the document for verification.

### 3.3 Tier 3: Transaction Row Mathematical Invariance

Every individual data record row must pass an internal currency audit before it is written to the database log. The calculated product of the milk quantity and the current pricing index must balance against the documented financial ledger allocation:

$$
\text{Calculated Revenue} = \text{Volume (Liters)} \times \text{Rate Per Liter}
$$

$$
\text{Abs}(\text{Calculated Revenue} - \text{Reported Amount}) \le 0.05 \text{ INR}
$$

A rounding tolerance of 0.05 Indian Rupees (INR) is embedded into the checking logic to accommodate micro-rounding behavior within varying processing points. Records that breach this mathematical condition are locked out from background database entry queues until they are explicitly verified or corrected by the user.

### 3.4 Tier 4: File-Level Cumulative Summary Reconciliation

Before finalizing document ingestion, the engine processes all validated rows to run a full reconciliation audit against the structural summary row extracted from the bottom of the document:

$$
\sum_{i=1}^{N} \text{Volume}_i = \text{Summary Document Volume}
$$

$$
\sum_{i=1}^{N} \text{Amount}_i = \text{Summary Document Amount}
$$

If the aggregated values deviate from the summary declarations, the application suspends the processing pipeline, flags the file status as structurally invalid, and warns the user of an internal document mismatch.

---

## 4. Functional Database Schema Extensions & Business Ledger Rules

### 4.1 Dexie.js Schema Definition Blueprint (v3.4.0 Baseline)

The underlying database architecture maps imported PDF transactions to the relational schema tracking configuration. The target transaction log schema updates to include specialized auditing data points:

```javascript
// Database definition parameters utilizing Dexie.js syntax structures
db.version(4).stores({
  milk_sessions_log: '++id, farm_id, session_date, [session_date+session_time], data_source, batch_correlation_id',
  milk_import_batches: '++batch_id, farm_id, ingestion_timestamp, file_fingerprint, reconciliation_status'
});
```

### 4.2 Data Model Definitions

```typescript
interface IMilkSessionLog {
  id?: number;
  farm_id: string;
  session_date: string; // ISO Baseline String Format: YYYY-MM-DD
  session_time: 'Morning' | 'Evening';
  milk_type: 'C' | 'B';
  sold_volume_liters: number;
  fat_percentage: number;
  snf_percentage: number;
  milk_price_per_liter: number;
  total_revenue: number;
  data_source: 'Manual' | 'OCR' | 'SMS_Parsing' | 'PDF_Import';
  batch_correlation_id: string; // Resolves relation mappings to the source batch
  user_override_applied: boolean;
  system_integrity_flags?: string[];
}
```

### 4.3 Core Ledger & Split-Can Handling Operations

- **Ledger Authority:** The document acts as the source of financial truth. When matching duplicate timeline indexes, the application prompts the user to either overwrite old local estimation variables or cleanly append the cooperative data.
- **Split-Can Multi-Pour Accommodations:** The system supports multiple independent pouring records for a single shift cycle. This ensures that split-can deliveries (such as distinct batches logged on the same evening shift) are recorded as separate database line items rather than overwriting past transaction rows.

---

## 5. Complete Field-First UI/UX & Localization Specification

### 5.1 Entry Point Configuration

The document ingestion framework is integrated directly into the core header action bar of the main **Milk Records Screen** (`/records/milk`). This layout bypasses multi-layered dashboard button groups to provide instant access to data entry workflows.

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Upload) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|  [ Active Calendar Filter Month: June 2026 ]                          |
|                                                                       |
|  +-----------------------------------------------------------------+  |
|  | Date   | Shift | Liters  | Fat/SNF     | Amount     | Status    |  |
|  +--------+-------+---------+-------------+------------+-----------+  |
|  | 01-06  | M     | 27.04 L | 4.3 / 9.10% | ₹1,014.27  | Validated |  |
|  | 01-06  | E     | 22.54 L | 4.6 / 8.70% | ₹868.92    | Validated |  |
|  +--------+-------+---------+-------------+------------+-----------+  |
|                                                                       |
+-----------------------------------------------------------------------+
```

### 5.2 Persistent Context-Aware Empty-State Interface

If an active calendar page contains zero verified ledger records, the data grid auto-collapses. The interface updates to display a specialized action template designed to guide the farmer toward document synchronization options:

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Upload) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|                     ┌───────────────────────────┐                     |
|                     │     [ Document Icon ]     │                     |
|                     │                           │                     |
|                     │ No Data Found for June    │                     |
|                     │ આ મહિનાનો કોઈ રેકોર્ડ નથી   │                     |
|                     └─────────────┬─────────────┘                     |
|                                   │                                   |
|                                   ▼                                   |
|                 +----------------───────────────────+                 |
|                 |    BUTTON: UPLOAD AMUL PDF REPORT   |                 |
|                 |      (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો)     |                 |
|                 +--------------------------------───+                 |
|                                                                       |
+-----------------------------------------------------------------------+
```

### 5.3 Report Import Review Screen (દૂધ અહેવાલ સમીક્ષા)

When anomalies are flagged during ingestion (e.g., unexpected data types or unusual variations), the application routes the user to an interactive review page before updating the local database.

#### Section 1: Top Reconciliation Card

- Displays a side-by-side reconciliation grid matching parsed sums against the printed file summary metrics.
- Uses a split-color alert container model: Light Green (#DCFCE7) specifies a perfect cross-check match; Light Red (#FEE2E2) highlights an active calculation mismatch.

#### Section 2: Status Queue Toggle Navigation

- **Action Required Tab:** Filters and isolates rows containing mathematical validation alerts or unexpected values that need confirmation.
- **Ready to Import Tab:** Groups perfectly validated transaction rows, allowing the user to skim the clean records queue before saving.

#### Section 3: High-Contrast Fat-Finger Action Cards

- Every error element renders an inline warning block with a target layout height of **60dp**. This ensures touch items remain highly usable when operated with dirty or gloved hands in outdoor farm conditions.
- **Approve Override Button:** Allows the farmer to manually verify and bypass dynamic volume alerts or biological warning states, ensuring complete data ownership remains with the user.

---

## 6. End-to-End Operational Lifecycle Pipeline

```
[ User Selects File ] ──► [ Local Binary Array Conversion ] ──► [ Background Web Worker Ingestion ]
                                                                                │
                                                                                ▼
[ Local Database Commit ] ◄── [ Review Queue UI Check ] ◄── [ Multi-Tier Mathematical Audits ]
```

1. **Ingestion Activation:** The farmer taps the file input action button inside the screen app bar, launching the native device storage picker to select the document target.
2. **Volatile Memory Processing:** The application captures the target document file pointer, streaming it into a local JavaScript `FileReader` layout. This loads the file contents directly into local device storage memory as a secure `ArrayBuffer` blob block without transmitting information to external cloud targets.
3. **Worker Thread Handshake:** The application shell sends the binary memory structure to an isolated background thread worker, executing the structural geometry coordinate extraction pipeline to avoid interface blocking or performance lagging.
4. **Data Validation Audit:** The extracted text grid passes through the alphanumeric, biological, and mathematical validation filters. If any data line throws a warning or matching error, the pipeline marks the entry batch configuration as tentative.
5. **Review Queue Routing:** If validation alerts are triggered, the engine opens the Report Import Review Screen. The user can manually inspect flagged entries, apply corrections, or force-approve warning states.
6. **Ledger DB Commit:** Once all item parameters are cleared or confirmed, the engine passes the structured array down to the local IndexedDB data table using atomic transaction blocks via Dexie.js. The interface displays a success confirmation badge, updates the financial analytics dashboard, and triggers background cloud backup synchronization queues.

---

## 7. Multilingual Vernacular Translation Map

The application uses an integrated string translations map to provide localized feedback messages across English, standard Hindi, and spoken Gujarati vernacular styles.

```json
{
  "translation_registry": {
    "engine_parsing_state": {
      "en": "Dairy Sathi is reading your Amul report. Please keep this application open.",
      "hi": "डेयरी साथी आपका अमूल रिपोर्ट पढ़ रहा है। कृपया इस ऐप को बंद न करें।",
      "gu": "ડેરી સાથી તમારો અમૂલનો રિપોર્ટ વાંચી રહ્યો છે. કૃપા કરીને એપ બંધ ન કરતા."
    },
    "split_delivery_detected": {
      "en": "Multiple milk deliveries detected for the same shift. Please confirm if this matches your receipt paper.",
      "hi": "एक ही शिफ्ट के लिए कई दूध प्रविष्टियाँ मिली हैं। कृपया अपनी रसीद से जाँच करें।",
      "gu": "એક જ ટાઈમમાં બે વાર દૂધ ભરેલું દેખાય છે. તમારા દૂધની પહોંચ સાથે ચેક કરી લો."
    },
    "mathematical_mismatch_error": {
      "en": "Error: The calculated amount does not match the printed total. Please use the edit button to adjust the values manually.",
      "hi": "त्रुटि: गणना की गई राशि रिपोर्ट से मेल नहीं खाती। कृपया सुधार के लिए एडिट बटन दबाएं।",
      "gu": "ભૂલ છે: ગણતરી કરેલી રકમ રિપોર્ટ સાથે મેચ થતી નથી. સુધારવા માટે એડિટ બટન દબાવો."
    }
  }
}
```

**User**: Now write complete technical specifications and product requirement for discussed feature in above conversation in context of my app.

Now write complete details.

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION & PRODUCT REQUIREMENTS DOCUMENT (PRD)

**Module Identifier:** `MILK-PDF-IMP`
**System Module Title:** Automated Coordinate-Based PDF Report Ingestion & Validation Framework
**Document Context:** Dairy Sathi Functional System Architecture Evolution (Baseline v11.4.6)
**Schema Implementation Baseline:** Version Baseline v3.4.0 (Extended from v3.2.0 Core NoSQL Baseline)
**Runtime Architecture Environment:** Decentralized Edge-Heavy Client Framework (React 19, Vite 6+, Dexie.js 4.0+, Tailwind CSS 4.0 Oxide Engine)
\*\* JavaScript Performance Policy:\*\* Bundle Size Budget Restrictions: **EXPLICITLY DISABLED** **Document Classification:** Production-Ready Core Engineering Blueprint

---

## 1. Executive Summary & Artifact Metadata

### 1.1 Document Overview

This document specifies the product requirements and technical architecture for the `MILK-PDF-IMP` module inside the Dairy Sathi Progressive Web Application (PWA). This module replaces manual data logging with an offline-first automated ingestion subsystem capable of processing multiline vector PDF transaction ledgers generated by milk cooperative software systems (such as the Amul cooperative data tracking system).

### 1.2 Architectural Positioning

Operating on a decentralized "Local-First Authority" paradigm, this module executes deep spatial reconstruction of structural document text layers entirely on the client edge using the device's native browser runtime. By processing files locally via isolated background hardware worker threads, the module eliminates server processing overhead and cloud processing fees. This guarantees 100% computational availability even in deep offline rural tracking environments characterized by total cellular disconnect (0G/2G states).

---

## 2. Product Requirements Specification (PRD)

### 2.1 Functional Scope & Problem Statement

Smallholder dairy producers across Gujarat receive structural digital or printed ledger statements from cooperative collection nodes at uniform intervals. These files summarize the twice-daily delivery transactions of the producer, tracking variables including liquid weight volume, lipid fat concentrations, solids-not-fat (SNF) contents, unit pricing evaluations, and gross payments.

Manually tracking these data points across 60 distinct milking shifts per month introduces significant friction and error rates. Traditional sequential text scraping utilities often produce garbage data layers because the generation engines inside cooperative distribution systems frequently render canvas strings out of read order. The `MILK-PDF-IMP` module provides an automated tool that converts text coordinates into cleanly structured database collections without data loss.

### 2.2 Functional Ingestion Use Cases & User Stories

- **Use Case 1: Contextual Header Import Activation**
  - *Actor:* Smallholder Producer.
  - *Preconditions:* Device is running the Dairy Sathi app. A month-wise or date-wise vector PDF report is saved in local device downloads.
  - *Workflow:* The producer opens the Milk Records view, taps the unified "Import Report" action icon inside the persistent top app header, selects the document file pointer via the native OS document selector picker intent, and initiates the processing pipeline.
- **Use Case 2: Multi-Pour/Split-Can Ingestion Preservation**
  - *Actor:* Automated Parsing Core / Database Synchronization Layer.
  - *Preconditions:* A single shift cycle contains multiple distinct delivery receipts (e.g., June 14, Evening Shift containing independent drops of 11.25 Liters and 13.48 Liters).
  - *Workflow:* The parsing engine recognizes the duplication of time slots, validates the independence of the rows, and registers them as distinct transaction logs linked under a unified correlation ID. This prevents the system from overwriting previous data dumps.
- **Use Case 3: Vernacular Post-Parsing Data Adjudication**
  - *Actor:* Smallholder Producer / Review Interface Screen.
  - *Preconditions:* The parsing framework discovers a mathematical inconsistency or biological parameter deviation inside an ingested text row.
  - *Workflow:* The application suspends automatic database insertion and opens an interactive, localized verification sheet. The farmer reviews the flagged errors using thumb-optimized actions (**60dp** minimum size parameters) in their native script (Gujarati/Hindi), and applies corrections or manual overrides before committing the data.

### 2.3 Business Rules Ledger Logic Matrix

The ingestion logic conforms to a strict data integrity matrix, categorized across functional validation gates:

| Rule ID | Domain Area | Enforced Rule Constraint | Error Degradation Path |
| --- | --- | --- | --- |
| `BR-MILK-01` | Data Sovereignty | Cooperative PDF imports are treated as official financial sources of truth. | Local overlapping estimates are cleanly updated or merged with verified co-op records. |
| `BR-MILK-02` | Multi-Pour Status | Multiple independent transaction lines within an identical date and shift combination are supported. | Registered as separate database records; duplicate checking requires absolute matches across Date, Shift, Volume, Fat, and SNF. |
| `BR-MILK-03` | User Override Power | Farmers retain ultimate authority over operational data logging blocks. | Biological anomalies or dynamic volume alerts can be force-approved with explicit user confirmation. |
| `BR-MILK-04` | Transaction Safety | Critical mathematical errors ($Volume \times Rate \neq Amount$) cannot be bypassed. | Ingestion is hard-blocked until the user manually updates or fixes the raw numeric values via the review UI. |

---

## 3. Architectural & Technical Specifications

### 3.1 Client-Side Processing Architecture

The execution pipeline is entirely localized within the user's browser stack using a dedicated Workbox Service Worker instance cache framework. When a file is selected, the application processes the content stream locally using the native `FileReader` API layer:

```
[Local File Input Pointer]
         │
         ▼ (Asynchronous Binary Streaming via FileReader API)
[ArrayBuffer Memory Allocation]
         │
         ▼ (Structured Clone PostMessage Serialization)
[Isolated Multi-Threaded Web Worker Sandbox: pdf.worker.js]
```

This isolates the complex matrix operations from the main browser thread, keeping the user interface smooth and responsive during long file imports.

### 3.2 Vector Geometry Coordinate Grouping Algorithm

Tabular cell components are derived dynamically by evaluating the physical vector dimensions of each character token string block. The extraction engine uses an unconstrained instance of Mozilla's `PDF.js` framework. It converts character positions using the vector placement transform array:

$$
\text{transform} = [a, b, c, d, e, f]
$$

The framework processes the spatial geometry parameters using the following step-by-step pipeline logic:

1. **Isolated Extraction Worker initialization:** Pass the raw layout data to the background worker script loop via an absolute `ArrayBuffer` payload reference target.
2. **Vertical Row Structural Grouping (**$Y$**-Axis Tracking):** Iterate through the text snapshot collection tokens. Extract coordinate element property `item.transform[5]` (Absolute canvas height tracking, $Y$). Group items that share the same horizontal centerline coordinate, or fall within a strict visual proximity threshold limit:

$$
\Delta Y \le 3.0\text{px}
$$

```
This tolerance step balances scanning variations caused by slight print or paper shifts.
```

3. **Horizontal Column Sorting (**$X$**-Axis Alignment):** Organize text fragments within a shared row index from left to right by sorting their starting horizontal coordinates (`item.transform[4]`, $X$) in ascending order. This layout sorting step re-aligns words that were saved out of order in the original PDF text stream.
4. **Row Filtering Logic:** Check the first entry (Index `0`) of each sorted row using a strict regular expression validation match:

$$
\text{Regex Check: } /^\d{2}-\d{2}-\d{4}\$/
$$

```
Lines that pass this check are registered as valid data entries. Headers, cooperative labels, signature rows, and white-space gaps are automatically filtered out.
```

5. **Relational Database Normalization:** Map the validated array elements sequentially to their matching data targets:

$$
\text{Sorted Row Array Index Position Map} \longrightarrow [Date, Shift, Liters, Fat, SNF, Rate, Amount]
$$

```javascript
// Local Geometry Construction Processor Core
export function sortTextTokensBySpatialMatrix(rawPdfItems) {
  const rowGridMap = {};
  const VERTICAL_PROXIMITY_LIMIT = 3.0; // Captures micro-deviations

  rawPdfItems.forEach(token => {
    const textContent = token.str.trim();
    if (!textContent) return;

    const absoluteX = token.transform[4];
    const absoluteY = token.transform[5];

    // Evaluate vertical row grouping proximity keys
    let resolvedYKey = Object.keys(rowGridMap).find(
      (registeredY) => Math.abs(parseFloat(registeredY) - absoluteY) <= VERTICAL_PROXIMITY_LIMIT
    );

    if (!resolvedYKey) {
      resolvedYKey = absoluteY.toString();
      rowGridMap[resolvedYKey] = [];
    }

    rowGridMap[resolvedYKey].push({ text: textContent, x: absoluteX });
  });

  // Sort canvas rows from top to bottom (PDF Y coordinate plane ascends upwards)
  const sortedVerticalRows = Object.keys(rowGridMap).sort((alpha, beta) => parseFloat(beta) - parseFloat(alpha));

  return sortedVerticalRows.map(yKey => {
    // Sort columns left-to-right based on ascending X matrix positions
    return rowGridMap[yKey]
      .sort((colA, colB) => colA.x - colB.x)
      .map(colObject => colAObject.text);
  });
}
```

### 3.3 Multi-Tier Data Validation Architecture Pipeline

```
       [Raw Structural Rows Array Output]
                       │
                       ▼
    +--------------------------------------+
    | TIER 1: Structural & Alphanumeric    | -> Checks Date formats and Enums
    +------------------┬-------------------+
                       │
                       ▼
    +--------------------------------------+
    | TIER 2: Biological Boundaries Matrix | -> Cow/Buffalo conditional checks
    +------------------┬-------------------+
                       │
                       ▼
    +--------------------------------------+
    | TIER 3: Financial Math Consistency   | -> Verifies Volume × Rate = Gross Amount
    +------------------┬-------------------+
                       │
                       ▼
    +--------------------------------------+
    | TIER 4: Document Summary Auditing    | -> Reconciles parsed sums with totals row
    +--------------------------------------+
```

- **Tier 1: Structural & Alphanumeric Sanity Assertions**
  - Verifies that the target row contains exactly seven populated column fields.
  - Validates that column index `1` maps cleanly to the shift options enum pattern: `^[ME]$`.
  - Asserts that all volumetric, quality metric, and asset calculation elements evaluate to valid positive numeric float structures.
- **Tier 2: Conditional Biological Property Constraints**
  - The application reads the document metadata header to automatically identify the herd type. It then runs field contents against specific physiological limits based on the animal species:

```typescript
type SpeciesKey = 'C' | 'B'; // C = Cow (Bovine), B = Buffalo (Bubaline)

interface IBiologicalBoundary {
  fatMin: number;
  fatMax: number;
  snfMin: number;
  snfMax: number;
}

const BiologicalValidationRegistry: Record<SpeciesKey, IBiologicalBoundary> = {
  'C': { fatMin: 3.0, fatMax: 5.5, snfMin: 8.0, snfMax: 9.5 },  // Cow constraints
  'B': { fatMin: 5.5, fatMax: 12.0, snfMin: 8.5, snfMax: 11.0 } // Buffalo constraints
};
```

- **Tier 3: Financial Mathematical Consistency Calculations**
  - The framework checks every processed line entry against a currency auditing formula to catch transcription errors:

$$
\text{Calculated Row Total} = \text{Parsed Liters Volume (Index 2)} \times \text{Parsed Rate Per Unit (Index 5)}
$$

$$
\text{Abs}(\text{Calculated Row Total} - \text{Parsed Total Amount (Index 6)}) \le 0.05 \text{ INR}
$$

```
Rows that deviate beyond this 0.05 INR rounding window are flagged as high-priority mathematical errors.
```

- **Tier 4: Document Summary Reconciliation Metrics**
  - The software verifies file consistency by summing all parsed transactions and comparing the totals to the summary row printed at the bottom of the report:

$$
\sum_{i=1}^{N} \text{Parsed Volumetric Output}_i = \text{Printed Document Summary Total Volume}
$$

$$
\sum_{i=1}^{N} \text{Parsed Financial Revenue}_i = \text{Printed Document Summary Total Payment}
$$

```
If the totals do not match, the application flags the entire batch as unverified, preventing background insertion to preserve ledger safety.
```

---

## 4. System Data Model & Dexie.js Schema Extensions

### 4.1 Database Table Structural Mapping Baseline v3.4.0

The data infrastructure scales up from the v3.2.0 foundation. It registers new schema tracking definitions inside IndexedDB via the Dexie.js database initialization layout:

```javascript
// Dexie.js Subsystem Database Setup
db.version(4).stores({
  milk_sessions_log: '++id, farm_id, session_date, [session_date+session_time], data_source, batch_correlation_id',
  milk_import_batches: '++batch_id, farm_id, ingestion_timestamp, file_fingerprint, reconciliation_status'
});
```

### 4.2 Schema Types & Relational Integrity Anchors

#### Table Object Definition 1: `milk_import_batches`

Tracks database transaction logs for each uploaded file layer.

```typescript
interface IMilkImportBatch {
  batch_id?: number;              // Autoincrement indexing key primary
  farm_id: string;                // External schema correlation link key
  ingestion_timestamp: number;    // Epoch millisecond processing timestamp
  file_name_source: string;       // Metadata file string identity tracker
  file_fingerprint: string;      // Unique SHA-256 hash used to prevent duplicate file uploads
  total_parsed_rows_count: number;// Ingested row counter metric
  sum_aggregate_volume: number;   // Calculated metric tracking cumulative volume
  sum_aggregate_amount: number;   // Calculated metric tracking cumulative financial revenue
  reconciliation_status: 'Matched' | 'Mismatch_Warning' | 'Critical_Error';
  unresolved_error_log_array: string[];
}
```

#### Table Object Definition 2: `milk_sessions_log`

Tracks the transactional data fields for individual milking shifts.

```typescript
interface IMilkSessionLog {
  id?: number;                     // Autoincrement index primary key
  farm_id: string;                 // Relational anchor link tying entry to farm profile
  session_date: string;            // Standardized date string matching pattern: YYYY-MM-DD
  session_time: 'Morning' | 'Evening'; // Enforced shift enumeration values
  milk_type: 'C' | 'B';            // Code identifier mapping animal species type
  sold_volume_liters: number;      // High-precision volume float component
  fat_percentage: number;          // Recorded milk fat concentration value
  snf_percentage: number;          // Recorded milk solids-not-fat value
  milk_price_per_liter: number;    // Calculated pricing value metrics
  total_revenue: number;           // Final calculated financial ledger allocation
  data_source: 'Manual' | 'OCR' | 'SMS_Parsing' | 'PDF_Import'; // Traceability descriptor enum
  batch_correlation_id: string;    // Relational tracking link pointing to the source import batch
  user_override_applied: boolean;  // Tracks manual overrides of biological parameters
  system_integrity_flags?: string[]; // Log array capturing system warning histories
}
```

---

## 5. Field-First User Interface (UI) Specifications

The user interface follows strict accessibility standards designed for rural agricultural environments. Every interactive layout element is optimized for visibility in direct, high-glare sunlight and low-light barns, featuring clear data displays and large touch targets to accommodate use with work-worn or gloved hands.

### 5.1 Header Navigation Integration Routing

The report import workflow is integrated directly into the header tracking components of the primary Milk Records screen view layer (`/records/milk`). This layout avoids deep multi-nested menu routes, giving farmers immediate access to file synchronization tools.

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Import) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|  [ View Filter Selector Button: June 2026 ]                           |
|                                                                       |
|  +-----------------------------------------------------------------+  |
|  | Date   | Shift | Volume  | Fat / SNF   | Gross Amount | Status  |  |
|  +--------+-------+---------+-------------+--------------+---------+  |
|  | 01-06  | M     | 27.04 L | 4.3 / 9.10% | ₹1,014.27    | Sync    |  |
|  | 01-06  | E     | 22.54 L | 4.6 / 8.70% | ₹868.92      | Sync    |  |
|  +--------+-------+---------+-------------+--------------+---------+  |
|                                                                       |
+-----------------------------------------------------------------------+
```

- **Header Structural Properties:**
  - **Total Component Height:** Enforces a structural height baseline of **64dp**.
  - **Left-Side UI Elements:** Back navigation layout button and main page title label text string: "Milk Records" (દૂધના રેકોર્ડ).
  - **Right-Side UI Action:** An explicit, high-contrast document upload button badge displaying the icon text "Import" (રિપોર્ટ). This touch interaction zone uses an expanded hit-box canvas size of **60x60dp** to make activation easy under field conditions.

### 5.2 Context-Aware Empty State Interface

When an active data view contains zero logged shift entries for the selected month, the central tabular overview grid collapses automatically. The interface updates to display a helpful action prompt that guides the user toward data sync tools:

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Import) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|                     ┌───────────────────────────┐                     |
|                     │     [ Document Icon ]     │                     |
|                     │                           │                     |
|                     │  No Data logged for June  │                     |
|                     │ આ મહિનાનો કોઈ રેકોર્ડ નથી   │                     |
|                     └─────────────┬─────────────┘                     |
|                                   │                                   |
|                                   ▼                                   |
|               +--------------------------------───────+               |
|               |    BUTTON: UPLOAD COOPERATIVE REPORT  |               |
|               |       (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો)       |               |
|               +--------------------------------───────+               |
|                                                                       |
+-----------------------------------------------------------------------+
```

- **Empty State Layout Properties:**
  - **Central Layout Alignment:** Centers the helper elements vertically and horizontally on the viewport canvas.
  - **Action Ingestion Button Parameters:** Enforces a minimum button target height of **60dp**. It features a solid high-contrast theme background color (#10B981) paired with clear title text styling: "Upload Cooperative Report" (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો). This provides an alternate, easy-to-use access point when no transaction history is present.

### 5.3 Report Import Review Screen Design Architecture

When a file import catches parsing issues or validation warnings, the application routes the user to a dedicated verification page before modifying local storage records.

#### Section 1: Top Financial Reconciliation Summary Card

- **Visual Presentation Matrix:** Displays data details using a clear grid card format.

```
┌───────────────────────────────────────────────────────────────────────┐
│ Batch Source File Name: DateWiseReport_6_2026.pdf                      │
├───────────────────────────────────────┬───────────────────────────────┤
│ Calculated Parsed Volume: 1574.82 L   │ Printed Report Volume: 1574.82 L│
├───────────────────────────────────────┼───────────────────────────────┤
│ Calculated Gross Revenue: ₹56,242.08  │ Printed Report Value: ₹56,242.08│
├───────────────────────────────────────┴───────────────────────────────┤
│ System Cross-Check Metric Reconciliation Validation Status: [ MATCH ] │
└───────────────────────────────────────────────────────────────────────┘
```

- **Contextual Status Background Styling:**
  - **Reconciliation Match State:** Uses a light green background tint (#DCFCE7) paired with a solid checkmark state badge asset component if the calculations match perfectly.
  - **Reconciliation Mismatch Warning State:** Switches the background template to a light red warning callout color (#FEE2E2), displays a prominent hazard icon indicator badge element, and hard-blocks the final entry submission pipeline until resolved.

#### Section 2: Split Queue Status Tabs Toggle

- The application splits processed inputs into two separate horizontal list panels:
  - **Tab A: Action Required (**`[Count]` **entries):** Gathers and highlights rows that triggered biological parameter alerts, pattern drift notifications, or syntax data parsing exceptions.
  - **Tab B: Ready to Import (**`[Count]` **entries):** Groups clean entries that successfully passed all data checking layers.

#### Section 3: High-Fidelity Mechanical Row Cards

- Every data entry card uses an expanded interaction footprint with a minimum layout height of **60dp** and **16dp** grid gutters to simplify thumb operation.
- **Inline Alert Display Design:** When a data point triggers an alert flag, the matching card container displays an expanded contextual menu overlay:

```
[ ! ] Date: 14-06-2026 | Shift: Evening (E) | Volume: 11.25 Liters | Total: ₹394.65
+-----------------------------------------------------------------------------+
| ⚠️ Verification Alert: Volumetric Pattern Shift Detected                     |
| Context: Delivery output registers 55% below the rolling 30-day average     |
| value track calculated for Evening Milk sessions (Avg: 25.41 Liters).       |
|                                                                             |
| [ Manual Edit Form Entry Trigger ]      [ Accept Override & Approve Record ]|
+-----------------------------------------------------------------------------+
```

### 5.4 Multi-Pour Visual Nesting Component

If the parsing script discovers multiple independent entries recorded for an identical date and shift combination, the application groups them under a nested accordion element layout. This helps the producer review multi-pour entries without confusing split-can transactions with duplicate data inputs:

```
▼ [ Date Index Group Header: 14-06-2026 ] ── Shift: Evening (E) [ Combined Session Vol: 24.73 L ]
  ├── Sub-Delivery Record Log Item 01: 11.25 L | 3.70% Fat concentration | Gross Payment: ₹394.65
  └── Sub-Delivery Record Log Item 02: 13.48 L | 3.70% Fat concentration | Gross Payment: ₹474.50
```

---

## 6. User Experience (UX) Fluid Patterns & Localization

### 6.1 Interactive State Handling Flows

```
[ Ingestion Activation Trigger ]
               │
               ▼
+----------------------------------------------+
| Full-Screen Progress Overlay Modal Rendering |
| Background Canvas Blur: 8px Radius           |
+----------------------┬-----------------------+
                       │
                       ▼
+----------------------------------------------+
| Real-Time Status Text Label Lifecycle        |
| Phase 1: "Reading report binary structures"  |
| Phase 2: "Sorting geometric layout grid"     |
| Phase 3: "Executing biological validation"   |
+----------------------------------------------+
```

The system manages the processing interface lifecycle through distinct functional states to keep the user informed during data extraction.

### 6.2 Dynamic Error Resolution Workflows

- **System Correction State Loop:** If an entry triggers a critical calculation error, the user taps the inline "Manual Edit Form Entry Trigger" option card element.
- **Inline Edit Modal Overlay:** The application opens an in-place editing pane. The text input blocks are styled with a clear font baseline family (**Roboto Mono**) to ensure numbers and decimals align properly for easy viewing and validation.
- **Real-Time Validation Verification Loop:** As the user keys in corrections, the interface runs live background arithmetic evaluations. The critical warning boundary card element transforms into a green success state once the equation matches cleanly:

$$
\text{Corrected Liters Value Input} \times \text{Corrected Rate Value Input} = \text{Reported Gross Row Amount}
$$

---

## 6.3 Comprehensive Multilingual Localization Mapping

The interface framework uses a pre-compiled translation catalog to provide clear, localized voice guidelines and text descriptions across English, Hindi, and regional Gujarati variants:

```json
{
  "system_localization_registry": {
    "engine_parsing_state": {
      "en": "Dairy Sathi is reading your Amul report. Please keep this application open.",
      "hi": "डेयरी साथी आपका अमूल रिपोर्ट पढ़ रहा है। कृपया इस ऐप को बंद न करें।",
      "gu": "ડેરી સાથી તમારો અમૂલનો રિપોર્ટ વાંચી રહ્યો છે. કૃપા કરીને એપ બંધ ન કરતા."
    },
    "split_delivery_detected": {
      "en": "Multiple milk deliveries detected for the same shift. Please confirm if this matches your receipt paper.",
      "hi": "एक ही शिफ्ट के लिए कई दूध प्रविष्टियाँ मिली हैं। कृपया अपनी रसीद से जाँच करें।",
      "gu": "એક જ ટાઈમમાં બે વાર દૂધ ભરેલું દેખાય છે. તમારા દૂધની પહોંચ સાથે ચેક કરી લો."
    },
    "mathematical_mismatch_error": {
      "en": "Error: The calculated amount does not match the printed total. Please use the edit button to adjust the values manually.",
      "hi": "त्रुटि: गणना की गई राशि रिपोर्ट से मेल नहीं खाती। कृपया सुधार के लिए एडिट बटन दबाएं।",
      "gu": "ભૂલ છે: ગણતરી કરેલી રકમ રિપોર્ટ સાથે મેચ થતી નથી. સુધારવા માટે એડિટ બટન દબાવો."
    }
  }
}
```

**User**: This feature is not going to replace manual milk collection recording feature this is additional features.

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION & PRODUCT REQUIREMENTS DOCUMENT (PRD)

**Module Identifier:** `MILK-PDF-IMP`
**System Module Title:** Automated Coordinate-Based PDF Report Ingestion & Validation Framework
**Document Context:** Dairy Sathi Functional System Architecture Evolution (Baseline v11.4.6)
**Schema Implementation Baseline:** Version Baseline v3.4.0 (Extended from v3.2.0 Core NoSQL Baseline)
**Runtime Architecture Environment:** Decentralized Edge-Heavy Client Framework (React 19, Vite 6+, Dexie.js 4.4+, Tailwind CSS 4.0 Oxide Engine)
**JavaScript Performance Policy:** Bundle Size Budget Restrictions: **EXPLICITLY DISABLED** (Heavy Client Edge Computation Paradigm)
**Document Status:** Approved Production Baseline Blueprint

---

## 1. Executive Summary & Product Vision

### 1.1 Project Context & Background

Dairy Sathi is a hybrid offline-first Progressive Web Application (PWA) designed for small-to-medium dairy farmers in rural Gujarat managing herds of 5–50 animals. The system operates on a decentralized "Local-First Authority" paradigm. The local device database is the absolute source of truth for all operational and financial ledgers, ensuring instant interface responsiveness and complete functionality even without internet connectivity (0G/2G states).

### 1.2 Module Purpose

The `MILK-PDF-IMP` module provides an automated ingestion pipeline that parses, structuralizes, and validates digital PDF summary logs generated by cooperative dairy society collections (such as Amul data systems).

This module does **NOT** replace the existing high-fidelity manual milk recording features, voice-first entry matrices, or thermal camera OCR capabilities of Dairy Sathi. Instead, it serves as an alternative, non-destructive bulk input layer. This layer minimizes human data-entry labor, handles historical records processing, and provides mathematical verification against official society billing records.

---

## 2. Product Requirements Specification (PRD)

### 2.1 Problem Statement

Farmers pouring milk at village cooperative collection centers twice daily receive monthly and date-wise performance summaries. While these documents are visually uniform when rendered via standard PDF view engines, their internal vector text layout layer is frequently fragmented, out-of-order, or jumbled horizontally.

Manual transcription of these logs introduces data latency and errors into the user's local dashboard. Standard linear text-scraping methods fail on these files, resulting in shifted cells or mismatched columns.

### 2.2 System Coexistence Strategy

The `MILK-PDF-IMP` subsystem acts as a companion ingestion path alongside the primary manual collection tools.

```
                                  ┌───────────────────────────┐
                                  │   Milk Records Subsystem  │
                                  └─────────────┬─────────────┘
                                                │
                        ┌───────────────────────┴───────────────────────┐
                        ▼                                               ▼
         ┌─────────────────────────────┐                 ┌─────────────────────────────┐
         │ Core Manual Entry Module    │                 │ Module: MILK-PDF-IMP        │
         │ - Real-Time Shift Capture   │                 │ - Bulk PDF Statement Ingest │
         │ - Voice-First UI Keying     │                 │ - Historical Synchronization│
         │ - On-Shed Estimation Logs   │                 │ - Society Ledger Grounding  │
         └──────────────┬──────────────┘                 └──────────────┬──────────────┘
                        │                                               │
                        └───────────────────────┬───────────────────────┘
                                                │
                                                ▼
                               ┌─────────────────────────────┐
                               │ Unified IndexedDB Ledger    │
                               │ Table: milk_sessions_log    │
                               └─────────────────────────────┘
```

The system coordinates data from both ingestion pipelines using these specific tracking behaviors:

- **Manual Input Module:** Remains the primary workflow for real-time tracking directly inside the milking shed. It logs instant milk volumes, household use, calf-feeding deltas, and estimated component ratios before society testing results arrive.
- **Automated PDF Import Subsystem:** Serves as the final operational grounding tool. It updates tentative records with official society metrics once the cooperative ledger sheets are generated.

### 2.3 Comprehensive Ingestion Use Cases

#### Use Case 1: Header-Driven File Import Activation

- **Primary Actor:** Smallholder Dairy Producer.
- **Preconditions:** The user has downloaded a date-wise or month-wise vector PDF summary statement onto device storage. The application is initialized on the primary Milk Records interface view (`/records/milk`).
- **Main Success Scenario:**
  1. User taps the standalone document import icon situated in the persistent top header application bar component.
  2. The application system triggers a native OS file abstraction picker intent modal overlay.
  3. User selects the target statement file pointer.
  4. The application handles file processing completely client-side, showing a localized modal overlay during execution.
  5. Clean entries pass automatically to data storage, and the screen renders an update summary.

#### Use Case 2: Multi-Pour/Split-Can Entry Resolution

- **Primary Actor:** Coordinate Parsing Core / Local Storage Ledger Subsystem.
- **Preconditions:** A single milking session contains multiple distinct delivery transactions (e.g., June 14, Evening Shift containing independent logs of 11.25 Liters and 13.48 Liters).
- **Main Success Scenario:**
  1. The sorting engine groups multiple text objects sharing matching or overlapping horizontal timelines.
  2. The validation processor flags the recurring time slot but confirms the independent data values across the rows.
  3. The ledger layer avoids overwriting the matching entries, mapping them instead as unique row entities sharing an identical batch correlation key.

#### Use Case 3: Localized Pre-Commit Review & Verification

- **Primary Actor:** Smallholder Producer / Review Interface Screen.
- **Preconditions:** The validation engine catches an anomalous value or a structural calculation change during layout extraction.
- **Main Success Scenario:**
  1. The pipeline halts background transaction insertion and opens the localized Report Import Review Screen.
  2. The interface highlights the row conflicts in high-contrast amber or red tones.
  3. The farmer inspects the issues using large, thumb-optimized targets (**60dp** minimum canvas heights).
  4. The user edits incorrect text fields inline or runs a manual verification override, allowing the clean data block to commit safely to local IndexedDB storage.

### 2.4 Detailed Business Rules & Ledger Logic Matrix

- `BR-IMP-001` **Ledger Authority Rule:** The society PDF statement acts as the financial source of truth for the local database. When matching duplicate timeline indexes, the application prompts the user to either update old local estimation variables or cleanly append the verified cooperative data.
- `BR-IMP-002` **Non-Destructive Multi-Pour Preservation:** The application allows multiple entry streams for the same date and shift combination. The system identifies an absolute duplicate only if the **Date**, **Shift**, **Liters**, **Fat**, and **SNF** are perfectly identical. Variations in weight or quality ratios are tracked as separate deliveries rather than overwriting past records.
- `BR-IMP-003` **Explicit User Override Boundary:** The validation system alerts users to potential data anomalies but does not create an impassable operational barrier. If an entry triggers a biological warning state (e.g., a rapid component deviation caused by dietary adjustments or feed changes), the farmer can use the override checkbox to approve the transaction log.
- `BR-IMP-004` **Invariant Financial Math Protection:** Structural mathematical failures ($Liters \times Unit Rate \neq Amount$) outside the standard 0.05 INR rounding tolerance value cannot be bypassed by user overrides. Ingestion for that specific row is suspended until the cell values are fixed via the manual edit modal.

---

## 3. Technical Architecture & Ingestion Mechanism

### 3.1 Client-Side Processing Pipeline

To guarantee complete data privacy and remove dependence on flaky rural internet connections, the entire parsing process executes inside the device browser container. Heavy third-party cloud optical character recognition engines are avoided. Instead, raw layout files are opened as in-memory data arrays and stripped directly on the edge.

```
[ Native Document Selector Intent ]
                 │
                 ▼ (Asynchronous Binary Streaming via FileReader API)
  [ ArrayBuffer Allocation in Browser Memory heap ]
                 │
                 ▼ (Structured Clone PostMessage Deserialization)
  [ Isolated Background Worker Execution Canvas Sandbox: pdf.worker.js ]
```

### 3.2 Vector Geometry Spatial Realignment Engine

تبويب data processing uses a coordinate-tracking model. tab cells are reconstructed by reading the horizontal and vertical vectors of individual text tokens on the canvas page grid.

```
                  PDF Page Grid Coordinate Architecture Base Plane
  (0, Y_Max) ┌────────────────────────────────────────────────────────┐
             │                                                        │
             │  Row Y_1 (item.transform[5] = 420.2px)                 │
             │  [Date: 15-06]      [Shift: E]      [Liters: 22.99]    │
             │   X_Min = 45.0px     X_Min = 95.0px  X_Min = 150.5px   │
             │                                                        │
             │  Row Y_2 (item.transform[5] = 405.1px)                 │
             │                                                        │
  (0,0)      └────────────────────────────────────────────────────────┘ (X_Max, 0)
```

The transformation array handles character scaling and absolute placement coordinates across the grid canvas layout:

$$
\text{transform} = [a, b, c, d, e, f]
$$

Where:

- $a, b, c, d$: Defines structural scaling, layout rotation metrics, and skew values.
- $e$: Represents the precise horizontal start coordinate ($X$-axis position). This property functions as the sorting key for mapping tokens to their database target columns.
- $f$: Represents the precise vertical start coordinate ($Y$-axis position). This property functions as the grouping key for combining tokens into distinct transaction lines.

### 3.3 Geometry Reconstruction & Cell Realignment Algorithm

The grouping utility re-orders displaced text characters by checking their coordinates on the visual layout canvas:

```javascript
/**
 * Processes a raw vector file using geometry coordinate mapping.
 * Organizes displaced text segments into a clean layout table.
 * * @param {ArrayBuffer} arrayBuffer Raw document binary array stream.
 * @returns {Promise<Array<Array<string>>>} Reconstructed data matrix array.
 */
export async function extractGeordinatedTableMatrix(arrayBuffer) {
  // Initialize worker thread with bundle limits disabled
  const pdfjsDist = await import('pdfjs-dist');
  const documentTask = pdfjsDist.getDocument({ data: arrayBuffer });
  const docInstance = await documentTask.promise;
  const globalMatrixStore = [];
  
  const VERTICAL_PROXIMITY_LIMIT_PX = 3.0; // Captures micro-alignments in grid lines

  for (let pageNum = 1; pageNum <= docInstance.numPages; pageNum++) {
    const pageObj = await docInstance.getPage(pageNum);
    const textSnapshot = await pageObj.getTextContent();
    const runtimeRowGrid = {};

    textSnapshot.items.forEach((tokenElement) => {
      const fieldString = tokenElement.str.trim();
      if (!fieldString) return; // Skip empty text placeholders

      const canvasX = tokenElement.transform[4];
      const canvasY = tokenElement.transform[5];

      // Identify vertical rows using proximity delta checks
      let associatedYKey = Object.keys(runtimeRowGrid).find(
        (registeredY) => Math.abs(parseFloat(registeredY) - canvasY) <= VERTICAL_PROXIMITY_LIMIT_PX
      );

      if (!associatedYKey) {
        associatedYKey = canvasY.toString();
        runtimeRowGrid[associatedYKey] = [];
      }

      runtimeRowGrid[associatedYKey].push({
        text: fieldString,
        xCoord: canvasX
      });
    });

    // Sort vertical rows from top to bottom (PDF canvas Y baseline rises upward)
    const sortedVerticalRowKeys = Object.keys(runtimeRowGrid).sort(
      (alpha, beta) => parseFloat(beta) - parseFloat(alpha)
    );

    sortedVerticalRowKeys.forEach((yKey) => {
      // Sort individual line row variables left-to-right (X axis ascending order)
      const orderedLineElements = runtimeRowGrid[yKey]
        .sort((itemA, itemB) => itemA.xCoord - itemB.xCoord)
        .map((sortedItem) => sortedItem.text);

      globalMatrixStore.push(orderedLineElements);
    });
  }

  return normalizeAndFilterStructuralMatrix(globalMatrixStore);
}

/**
 * Filters document row extractions using structural typing targets.
 * Removes headers, whitespace tokens, and metadata footnotes.
 */
function normalizeAndFilterStructuralMatrix(rawMatrix) {
  const DATE_VALIDATION_REGEX = /^\d{2}-\d{2}-\d{4}$/;
  
  return rawMatrix.filter((rowLine) => {
    if (rowLine.length === 0) return false;
    const cleanLeadingCell = rowLine[0].trim();
    // Keep only rows containing a valid date string signature
    return DATE_VALIDATION_REGEX.test(cleanLeadingCell);
  });
}
```

---

## 4. Multi-Tier Data Validation Architecture Pipeline

Processed data arrays must clear four distinct functional validation gates before updating local database structures:

```
    [ Reconstructed Geometry Rows Data Stream ]
                         │
                         ▼
┌────────────────────────────────────────────────────────┐
│ TIER 1: Structural & Alphanumeric Integrity Check      │
│ Ensures array formatting constraints and data types    │
└────────────────────────┬───────────────────────────────┘
                         │
                         ▼
┌────────────────────────────────────────────────────────┐
│ TIER 2: Conditional Biological Property Constraints     │
│ Enforces breed physiological limits based on species   │
└────────────────────────┬───────────────────────────────┘
                         │
                         ▼
┌────────────────────────────────────────────────────────┐
│ TIER 3: Individual Financial Invariance Auditing       │
│ Re-calculates multiplication formulas: Vol × Rate = Gross│
└────────────────────────┬───────────────────────────────┘
                         │
                         ▼
┌────────────────────────────────────────────────────────┐
│ TIER 4: Document Summary Reconciliation Validation     │
│ Matches aggregated row totals with statement footers   │
└────────────────────────────────────────────────────────┘
```

### 4.1 Tier 1: Structural & Alphanumeric Typing Assertions

- **Column Footprint Integrity:** Every data row must map into seven populated column slots. Short or clipped lines generate a formatting error alert.
- **Shift Enumeration Compliance:** Column Index `1` must resolve to either `M` (Morning shift) or `E` (Evening shift).
- **Positive Numeric Validation:** Numeric parameters representing milk volume weight vectors, ingredient percentages, and financial items must evaluate to valid positive numbers ($x > 0.00$).

### 4.2 Tier 2: Conditional Biological Property Constraints

The system checks data entries against standard mammalian biological ceilings to detect cell misalignment or data parsing errors. The engine checks the document header to identify the herd type, adjusting validation limits based on the animal species:

```typescript
export type AnimalSpeciesToken = 'C' | 'B'; // 'C' = Bovine Cow, 'B' = Bubaline Buffalo

interface IPhysiologicalConstraintProfile {
  speciesLabel: string;
  lipidFatFloor: number;
  lipidFatCeiling: number;
  solidsNotFatFloor: number;
  solidsNotFatCeiling: number;
}

export const BiologicalValidationMatrix: Record<AnimalSpeciesToken, IPhysiologicalConstraintProfile> = {
  'C': {
    speciesLabel: 'Bovine (Cow)',
    lipidFatFloor: 3.0,
    lipidFatCeiling: 5.5,
    solidsNotFatFloor: 8.0,
    solidsNotFatCeiling: 9.5
  },
  'B': {
    speciesLabel: 'Bubaline (Buffalo)',
    lipidFatFloor: 5.5,
    lipidFatCeiling: 12.0,
    solidsNotFatFloor: 8.5,
    solidsNotFatCeiling: 11.0
  }
};
```

### 4.3 Tier 3: Transaction Row Mathematical Invariance

The pipeline checks every processed line entry against a currency auditing formula to prevent transaction log balance errors:

$$
\text{Calculated Row Payment} = \text{Parsed Liters (Index 2)} \times \text{Parsed Unit Price Rate (Index 5)}
$$

$$
\text{Abs}(\text{Calculated Row Payment} - \text{Reported Gross Row Amount (Index 6)}) \le 0.05 \text{ INR}
$$

Transactions that deviate beyond this 0.05 INR rounding window are flagged as high-priority mathematical errors, freezing pipeline processing until corrected.

### 4.4 Tier 4: Document Summary Reconciliation Metrics

Before data insertion, the aggregation script totals all parsed transaction values and runs a validation cross-check against the official summary row printed at the bottom of the statement:

$$
\sum_{n=1}^{N} \text{Parsed Volume Vector}_n = \text{Document Printed Summary Weight Parameter}
$$

$$
\sum_{n=1}^{N} \text{Parsed Revenue Vector}_n = \text{Document Printed Summary Cash Valuation}
$$

If the aggregated values deviate from the summary declarations, the application suspends the processing pipeline, flags the file status as structurally invalid, and warns the user of an internal document mismatch.

---

## 5. System Data Model & Dexie.js Schema Extensions

### 5.1 NoSQL IndexedDB Storage Blueprint Baseline v3.4.0

The structural database design updates the v3.2.0 baseline. It sets up new indexing paths and registers tracking tables using the Dexie.js initialization engine:

```javascript
// Dexie.js Storage Definition
db.version(4).stores({
  milk_sessions_log: '++id, farm_id, session_date, [session_date+session_time], data_source, batch_correlation_id',
  milk_import_batches: '++batch_id, farm_id, ingestion_timestamp, file_fingerprint, reconciliation_status'
});
```

### 5.2 Schema Relational Interface Typing Definitions

```typescript
export interface IMilkImportBatch {
  batch_id?: number;               // Automated primary key index tracking
  farm_id: string;                 // Relational anchor link tying batch to farm identity
  ingestion_timestamp: number;     // Epoch millisecond execution timestamp
  file_name_source: string;        // String metadata detailing tracking file lineage
  file_fingerprint: string;       // SHA-256 validation code to block duplicate file uploads
  total_parsed_rows_count: number; // Counter tracking extracted data entities
  sum_aggregate_volume: number;    // Floating point summation of extracted weights
  sum_aggregate_amount: number;    // Currency float tracking extracted revenue values
  reconciliation_status: 'Matched' | 'Warning_Anomaly' | 'Critical_Math_Error';
  unresolved_error_log_array: string[];
}

export interface IMilkSessionLog {
  id?: number;                      // Automated primary data row indexing key
  farm_id: string;                  // System validation relational tracking code
  session_date: string;             // ISO Date mapping element layout string: YYYY-MM-DD
  session_time: 'Morning' | 'Evening'; // Enforced shift enumeration options
  milk_type: 'C' | 'B';             // Animal category variable token
  sold_volume_liters: number;       // High-precision physical measurement float
  fat_percentage: number;           // Monitored quality ratio value element
  snf_percentage: number;           // Monitored quality ratio value element
  milk_price_per_liter: number;     // Extracted price rating calculation marker
  total_revenue: number;            // Final verified transaction value metric
  data_source: 'Manual' | 'OCR' | 'SMS_Parsing' | 'PDF_Import'; // Audit trail flag
  batch_correlation_id: string;     // Relational link pointing back to the import batch
  user_override_applied: boolean;   // Flags manual override of biological parameters
  system_integrity_flags?: string[]; // Array cataloging system warning histories
}
```

---

## 6. Field-First User Interface (UI) Specifications

The user interface follows strict accessibility standards designed for rural agricultural environments. Every interactive layout element is optimized for visibility in direct, high-glare sunlight and low-light barns, featuring clear data displays and large touch targets to accommodate use with work-worn or gloved hands.

### 6.1 Top Header Action Bar Configuration

The report import workflow is integrated directly into the header bar components of the primary Milk Records screen view layer (`/records/milk`). This layout avoids deep multi-nested menu routes, giving farmers immediate access to file synchronization tools.

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Import) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|  [ View Filter Selector Button: June 2026 ]                           |
|                                                                       |
|  +-----------------------------------------------------------------+  |
|  | Date   | Shift | Volume  | Fat / SNF   | Gross Amount | Status  |  |
|  +--------+-------+---------+-------------+--------------+---------+  |
|  | 01-06  | M     | 27.04 L | 4.3 / 9.10% | ₹1,014.27    | Sync    |  |
|  | 01-06  | E     | 22.54 L | 4.6 / 8.70% | ₹868.92      | Sync    |  |
|  +--------+-------+---------+-------------+--------------+---------+  |
|                                                                       |
+-----------------------------------------------------------------------+
```

- **Header Component Dimensions:** Uses a fixed horizontal bar with a layout height of **64dp**.
- **Left Alignment Elements:** Back navigation chevron button, followed by the screen title text container: "Milk Records" (દૂધના રેકોર્ડ).
- **Right Alignment Elements:** An absolute document icon layout button displaying clear text: "Import" (રિપોર્ટ). The touch target size is expanded to **60x60dp** to simplify use with wet or dirty hands in the field.

### 6.2 Context-Aware Empty State View Prompt Card

When an active data grid view contains zero entries for the selected month, the central tabular layout collapses. The screen layout updates to render a dedicated helper card that directs users toward data import utilities:

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Import) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|                     ┌───────────────────────────┐                     |
|                     │     [ Document Icon ]     │                     |
|                     │                           │                     |
|                     │  No Data logged for June  │                     |
|                     │ આ મહિનાનો કોઈ રેકોર્ડ નથી   │                     |
|                     └─────────────┬─────────────┘                     |
|                                   │                                   |
|                                   ▼                                   |
|               +--------------------------------───────+               |
|               |    BUTTON: UPLOAD COOPERATIVE REPORT  |               |
|               |       (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો)       |               |
|               +--------------------------------───────+               |
|                                                                       |
+-----------------------------------------------------------------------+
```

- **Empty State Layout Properties:**
  - Centers elements vertically and horizontally within the viewport canvas.
  - **Action Button Footprint:** Enforces a minimum touch target height of **60dp**. It features a solid high-contrast background color (#10B981) paired with a clear title text instruction: "Upload Cooperative Report" (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો). This provides an alternate, easy-to-use access point when no transaction history is present.

### 6.3 Report Import Review Screen Design Architecture

When a file import catches parsing issues or validation warnings, the application routes the user to a dedicated verification page before modifying local storage records.

#### Section 1: Financial Reconciliation Card Overview

Renders a structured comparison grid matching extracted file inputs with summary totals printed on the statement sheet:

```
┌───────────────────────────────────────────────────────────────────────┐
│ Batch Source File Lineage Identity: DateWiseReport_6_2026.pdf         │
├───────────────────────────────────────┬───────────────────────────────┤
│ Calculated Ingested Volume: 1574.82 L │ Statement Total Vol: 1574.82 L│
├───────────────────────────────────────┼───────────────────────────────┤
│ Calculated Ingested Revenue: ₹56,242.08│ Statement Total Cash: ₹56,242.08│
├───────────────────────────────────────┴───────────────────────────────┤
│ System Cross-Check Metric Reconciliation Validation Status: [ MATCH ] │
└───────────────────────────────────────────────────────────────────────┘
```

- **Contextual Card Background States:**
  - **Reconciliation Cleared Match State:** Uses a light green container fill tint (#DCFCE7) paired with a solid checkmark state asset component if the calculations match perfectly.
  - **Reconciliation Mismatch Error State:** Switches the card background template to a light red warning color (#FEE2E2), displays an explicit hazard indicator badge element, and blocks final data saving until the values are resolved.

#### Section 2: Split Queue Status Tabs Toggle

- Separates data items into two independent horizontal toggle lists:
  - **Action Required Tab (**`[Count]` **item lines):** Gathers and isolates rows that triggered biological parameter alerts, pattern drift notifications, or syntax data parsing exceptions.
  - **Ready to Import Tab (**`[Count]` **item lines):** Groups clean entries that successfully passed all data checking layers.

#### Section 3: High-Fidelity Mechanical Row Cards

- Every data row item inside the review queues is rendered within an expandable card layout utilizing a thumb-optimized canvas height footprint of **60dp**.
- **Inline Alert Overlay Interface:** When a row triggers a data anomaly flag, the matching card panel displays an expanded warning callout menu:

```
[ ! ] Date: 14-06-2026 | Shift: Evening (E) | Volume: 11.25 Liters | Total: ₹394.65
+-----------------------------------------------------------------------------+
| ⚠️ Verification Alert: Volumetric Pattern Shift Detected                     |
| Context: Delivery output registers 55% below the rolling 30-day average     |
| value track calculated for Evening Milk sessions (Avg: 25.41 Liters).       |
|                                                                             |
| [ Manual Edit Form Entry Trigger ]      [ Accept Override & Approve Record ]|
+-----------------------------------------------------------------------------+
```

- **Interactive Elements:**
  - **Manual Edit Button:** Opens an overlay modal form with text blocks using high-legibility fixed fonts (**Roboto Mono**) to align digits and decimals cleanly. This makes validation checks easy for users with low digital literacy.
  - **Accept Override & Approve Button:** Active exclusively for non-critical warnings (like biological anomalies or split-pour entries). Tapping this confirms manual validation and moves the record card into the clean import queue. This action button is permanently locked for critical mathematical errors ($L \times R \neq A$) until cell numbers are corrected.

### 6.4 Multi-Pour Visual Nesting Component

If the parsing script discovers multiple independent entries recorded for an identical date and shift combination, the application groups them under a nested accordion element layout. This helps the producer review multi-pour entries without confusing split-can transactions with duplicate data inputs:

```
▼ [ Date Index Group Header: 14-06-2026 ] ── Shift: Evening (E) [ Combined Session Vol: 24.73 L ]
  ├── Sub-Delivery Record Log Item 01: 11.25 L | 3.70% Fat concentration | Gross Payment: ₹394.65
  └── Sub-Delivery Record Log Item 02: 13.48 L | 3.70% Fat concentration | Gross Payment: ₹474.50
```

---

## 7. End-to-End Operational Lifecycle Pipeline

```
  [ User Form Upload Touch Trigger ]
                  │
                  ▼
  [ Local Binary Buffer File Streaming via FileReader ]
                  │
                  ▼
  [ Thread Worker PostMessage Spatial Matrix Ingestion Loop ]
                  │
                  ▼
  [ Multi-Tier Alphanumeric, Biological, and Financial Math Audits ]
                  │
                  ▼
  [ State Validation Router Verification Check Gate ]
                  │
        ┌─────────┴─────────┐
        ▼ (Errors Found)    ▼ (Data Is Clean)
┌───────────────┐   ┌───────────────┐
│ Review Sheet  │   │ Direct Atomic │
│ UI Ingestion  │   │ Dexie.js      │
│ Redirection   │   │ DB Insertion  │
└───────┬───────┘   └───────┬───────┘
        │                   │
        └─────────┬─────────┘
                  │
                  ▼
  [ UI Update & Financial Dashboard Sync Refresh Banners ]
```

1. **Activation Trigger:** The user taps the document import icon button inside the Milk Records screen app bar. This launches the native OS file abstraction picker intent to select a saved statement file.
2. **Volatile Memory Streaming:** The browser reads the selected file pointer locally using the native `FileReader` API layer. This loads the file bytes into active client engine memory as an isolated `ArrayBuffer` blob block without transmitting information to external cloud database relays.
3. **Thread Worker Handshake:** The application shell sends the binary memory structure to an isolated background thread worker (`pdf.worker.js`), executing the structural geometry coordinate extraction pipeline to avoid interface blocking or performance lagging.
4. **Data Validation Audit:** The extracted text grid passes through the alphanumeric, biological, and mathematical validation filters. If any data line throws a warning or matching error, the pipeline marks the entry batch configuration as tentative.
5. **Review Queue Routing:** If validation alerts are triggered, the engine opens the Report Import Review Screen. The user can manually inspect flagged entries, apply corrections, or force-approve warning states.
6. **Ledger DB Commit:** Once all item parameters are cleared or confirmed, the engine passes the structured array down to the local IndexedDB data table using atomic transaction blocks via Dexie.js. The interface displays a success confirmation badge, updates the financial analytics dashboard, and triggers background cloud backup synchronization queues.

---

## 8. Comprehensive Multilingual Localization Mapping

The application uses an integrated string translations map to provide localized feedback messages across English, standard Hindi, and spoken Gujarati vernacular styles:

```json
{
  "system_localization_registry": {
    "engine_parsing_state": {
      "en": "Dairy Sathi is reading your Amul report. Please keep this application open.",
      "hi": "डेयरी साथी आपका अमूल रिपोर्ट पढ़ रहा है। कृपया इस ऐप को बंद न करें।",
      "gu": "ડેરી સાથી તમારો અમૂલનો રિપોર્ટ વાંચી રહ્યો છે. કૃપા કરીને એપ બંધ ન કરતા."
    },
    "split_delivery_detected": {
      "en": "Multiple milk deliveries detected for the same shift. Please confirm if this matches your receipt paper.",
      "hi": "एक ही शिफ्ट के लिए कई दूध प्रविष्टियाँ मिली हैं। कृपया अपनी रसीद से जाँच करें।",
      "gu": "એક જ ટાઈમમાં બે વાર દૂધ ભરેલું દેખાય છે. તમારા દૂધની પહોંચ સાથે ચેક કરી લો."
    },
    "mathematical_mismatch_error": {
      "en": "Error: The calculated amount does not match the printed total. Please use the edit button to adjust the values manually.",
      "hi": "त्रुटि: गणना की गई राशि रिपोर्ट से मेल नहीं खाती। कृपया सुधार के लिए एडिट बटन दबाएं।",
      "gu": "ભૂલ છે: ગણતરી કરેલી રકમ રિપોર્ટ સાથે મેચ થતી નથી. સુધારવા માટે એડિટ બટન દબાવો."
    }
  }
}
```

**User**: Compare buisness rules for manual milk record buisness rules against this system buisness rules and find out anomollies .

**Gemini**:

# BUSINESS RULES COMPARISON & ANOMALY DISCOVERY REPORT

**Module Identifier:** `MILK-COMP-AUDIT`
**System Layer:** Core Business Rules Validation Subsystem / Ledger Reconciliation Pipelines
**Document Context:** Dairy Sathi Architectural Evolution Baseline (v11.4.6 Compatibility)
**Data Infrastructure Baseline:** Hybrid Storage Schema Matrix v3.4.0 (Dexie.js 4.4+ / IndexedDB Edge-First Layer)
**Execution Environment Client Engine:** React 19, Vite 6+, Zod v4.4+, Zustand v5.0+
**Bundle Size Constraints:** **EXPLICITLY DISABLED** (Decentralized Local Compute Model)

---

## 1. Architectural Overview & Context Integration

This specification details the structural comparison between the **Manual Milk Recording Business Rules** (established under the baseline `production_records` and `milk_records` core handoff architecture) and the **Automated Coordinate-Based PDF Statement Ingestion Subsystem** (`MILK-PDF-IMP`).

Operating on an offline-first "Local-First Authority" paradigm, Dairy Sathi requires absolute predictability within its business engine layers. Adding an automated bulk ingestion pipeline next to manual, voice-first, or camera-driven inputs creates structural logic gaps. This document identifies these validation differences and provides programmatic fixes to prevent database corruption or inaccurate accounting across the farm dashboard layers.

---

## 2. Business Rules Comparison Matrix

The following architectural ledger compares the functional rules of both data ingestion engines:

| Functional Domain | Core Manual / Voice Recording Rules (v11.4.6 Baseline) | Automated PDF Ingestion Subsystem Rules (`MILK-PDF-IMP`) |
| --- | --- | --- |
| **Primary Ingestion Data Anchor** | **The "Sold-First" Allocation Method:** Total Production is a calculated field derived by adding household use and calf feeding numbers to the base sales weight. | **The "Receipt-First" Verification Method:** Raw Cooperative Sales are the absolute anchor. Household, calf, and waste variables are completely absent from the source document binary. |
| **Data Ingestion Frequency & Grid** | **Bi-Monthly Block Summary Windows:** Records are tied strictly to uniform 15-day cooperative payment cycles (1st–15th, 16th–End of Month). | **Date-Wise Dual Shift Rows:** Consists of fine-grained shift entries logged twice daily ($M$ and $E$) or summary entries tracking an entire fiscal year block. |
| **Validation Error Thresholds** | **Flexible Variable Tolerance:** Employs a 1% floating percentage buffer limit for matching calculations before flagging fields in yellow warnings. | **Fixed Currency Constraint:** Rejects processing if row evaluations deviate by more than $\pm 0.05 \text{ INR}$ (5 Paise hard-coded limit) from the printed statement. |
| **Financial Ledger Automation Hooks** | **Instant Cascading Accounting:** Committing a valid record automatically generates a corresponding entry in the `financial_transactions` table (`Income > Milk Sales`). | **Bulk Batch Synchronization:** Processes large transaction logs spanning months at a time, skipping single row accounting generation to avoid duplicate tracking. |
| **Biological State Lockouts** | **Hard Blockades:** Prevents entry if the animal profile is flagged as "Dry" or is currently inside a veterinary medicine withdrawal protection window. | **Historical Audit Trail Log:** Imports records as an official transaction history log, bypassing active animal status checks to preserve past ledger accuracy. |

---

## 3. Core Structural Anomalies & Business Conflicts Discovery Log

### Anomaly 1: The "Sold-First" Mathematical Disconnect (Analytics Distortion)

- **The Conflict:** The manual recording system relies on a calculation formula to establish real farm production numbers:

  $$
  \text{Total Production} = \text{Milk Sold} + \text{Calf Feed} + \text{Home Use} + \text{Waste}
  $$

  Because cooperative PDF reports contain only the `Milk Sold` value, automated parsing pipelines register household use, calf feed, and waste as `0` or `null`.
- **The Downstream Risk:** When a user mixes manual logs with raw PDF imports, the analytics dashboards generate broken production metrics. The system falsely detects a massive drop in total milk volume because the on-shed allocation numbers are missing from the parsed PDF block, corrupting the farm's lactation curve models.

### Anomaly 2: Financial Transaction Multiplication (Double Accounting Loop)

- **The Conflict:** Under manual entry rules, saving a record automatically generates a linked ledger sheet item (`Income > Milk Sales`). The PDF ingestion engine processes highly granular rows for up to 60 shifts per month.
- **The Downstream Risk:** If the import engine executes the default manual save hook on every parsed date-wise shift line item, it causes massive **double-counting of income** if manual estimations were already logged for those dates. P&L reports become inaccurate, inflating the net profit calculations used for Kisan Credit Card (KCC) loan eligibility checks.

### Anomaly 3: Temporal Aggregation Alignment Clash (Schema Fragmentation)

- **The Conflict:** The core database schema uses a unified `milk_records` design organized around a single row per 15-day block. Conversely, the cooperative print layer runs on a two-row-per-day grid (Morning and Evening pours).
- **The Downstream Risk:** Attempting to force daily shift entries into a table built for bi-monthly block summaries violates database constraints, breaking indexing paths and crashing data sorting mechanisms within local storage.

### Anomaly 4: Validation Rule Conflict (The Dry-Period Blockade)

- **The Conflict:** Manual entry uses a hard Zod validation barrier that blocks saving records for animals marked as "Dry." However, a farmer uploading an official historical PDF statement will frequently process lines from months when certain animals *were* milking but are now dry.
- **The Downstream Risk:** The validation engine flags past records as biological errors, blocking the file import entirely and forcing the user into an endless correction loop for historically accurate information.

---

## 4. Remediation Engineering & Schema Normalization Blueprint

To fix these conflicts without introducing performance issues, the database architecture updates from schema version v3.2.0 to **v3.4.0**. This architecture uses an extraction pipeline that splits incoming data into separate biological and financial tracking tables.

```
                  ┌─────────────────────────────────┐
                  │ Ingested Cooperative PDF Report │
                  └────────────────┬────────────────┘
                                   │
                 Execute Matrix Extraction Loop
                                   │
                                   ▼
                ┌─────────────────────────────────────┐
                │ Split Data Transformation Pipeline │
                └──────────────────┬──────────────────┘
                                   │
         ┌─────────────────────────┴─────────────────────────┐
         ▼                                                   ▼
┌───────────────────────────────┐           ┌───────────────────────────────┐
│ milk_coop_ledger (Financial)  │           │ production_records (Biological)│
│ Tracks precise shift returns  │           │ Consolidated 15-day blocks    │
│ to match bank statements.     │           │ with household metrics intact │
└───────────────────────────────┘           └───────────────────────────────┘
```

### 4.1 Upgraded Schema Architecture Definition (v3.4.0 Baseline)

```typescript
// Extended Schema Mapping Layers Built Natively Over Dexie.js 4.4+
export interface IMilkCoopLedger {
  id?: number;                     // Internal primary autoincrement key
  farmer_id: string;               // Foreign database structural mapping anchor
  pour_date: string;               // Unified ISO Date String: YYYY-MM-DD
  pour_shift: 'M' | 'E';           // Shift indicator enumeration
  registered_liters: number;       // High-precision float weight measurement
  recorded_fat: number;            // Quality ratio tracking value
  recorded_snf: number;            // Quality ratio tracking value
  unit_rate_applied: number;       // Exact per-liter value calculation index
  gross_payout_amount: number;     // Absolute financial asset valuation matrix
  import_batch_id: string;         // Unique relationship mapping key
  reconciliation_status: 'Unreconciled' | 'Audited_Match' | 'Variance_Alert';
}
```

### 4.2 Zod Execution Validation Pipeline (Remediation Core)

```typescript
import { z } from 'zod';

// Advanced Remediation Rule Evaluator Engine
export const CoopLedgerValidationSchema = z.object({
  farmer_id: z.string().uuid(),
  pour_date: z.string().regex(/^\d{4}-\d{2}-\d{2}$/, "Invalid ISO chronological configuration"),
  pour_shift: z.enum(['M', 'E']),
  registered_liters: z.number().positive().max(150.00), // Herd weight vector upper bound
  recorded_fat: z.number().transform((val, ctx) => {
    // Dynamic animal type evaluation logic bypasses manual dry blocks
    if (val < 3.0 || val > 12.0) {
      ctx.addIssue({ code: z.ZodIssueCode.custom, message: "Value breaches biological baseline thresholds" });
    }
    return val;
  }),
  recorded_snf: z.number().min(8.0).max(11.0),
  unit_rate_applied: z.number().positive(),
  gross_payout_amount: z.number().positive()
}).refine((data) => {
  const calculatedProduct = data.registered_liters * data.unit_rate_applied;
  const operationalDeviation = Math.abs(calculatedProduct - data.gross_payout_amount);
  return operationalDeviation <= 0.05; // Enforces the hard 5-paise verification check
}, {
  message: "Critical Error: Financial discrepancy matches transcription failure patterns",
  path: ['gross_payout_amount']
});
```

### 4.3 Atomic Data Reconciliation & Safe Ingestion Script

This transaction process reads the granular shift records from the PDF report, saves them to the financial history logs, and safely updates the core production tables without overwriting on-farm consumption numbers or triggering duplicate entries.

```javascript
import Dexie from 'dexie';

export async function executeSafeTransactionIngest(databaseInstance, cleanRowsPayload, batchMetadata) {
  return await databaseInstance.transaction('rw', [
    databaseInstance.milk_coop_ledger,
    databaseInstance.milk_records,
    databaseInstance.financial_transactions
  ], async () => {
    
    // Group records by bi-monthly blocks to prevent calculation errors
    const evaluationBlockMap = groupRowsByBiMonthlyWindows(cleanRowsPayload);

    for (const [blockKey, shiftRecordsArray] of Object.entries(evaluationBlockMap)) {
      const { periodStart, periodEnd } = decodeBlockKey(blockKey);

      // 1. Audit Check: Look for pre-existing manual entries for this period
      const existingManualSummary = await databaseInstance.milk_records
        .where('period_start').equals(periodStart)
        .and(rec => rec.period_end === periodEnd)
        .first();

      // Calculate total values parsed from the PDF document block
      const aggregateCoopVolume = shiftRecordsArray.reduce((acc, row) => acc + row.registered_liters, 0);
      const aggregateCoopGross = shiftRecordsArray.reduce((acc, row) => acc + row.gross_payout_amount, 0);
      const computedAverageFat = calculateWeightedFatAverage(shiftRecordsArray);

      if (existingManualSummary) {
        // Safe Merge Path: Update sales fields while preserving local family use numbers
        await databaseInstance.milk_records.update(existingManualSummary.milk_record_id, {
          milk_sold_liters: aggregateCoopVolume,
          price_per_liter: aggregateCoopGross / aggregateCoopVolume,
          average_fat_percentage: computedAverageFat,
          sale_price_total: aggregateCoopGross,
          entry_method: 'PDF_Import',
          data_source: 'Cooperative_Statement'
        });

        // Update the linked income record to keep P&L sheets accurate
        if (existingManualSummary.income_transaction_id) {
          await databaseInstance.financial_transactions.update(existingManualSummary.income_transaction_id, {
            amount: aggregateCoopGross,
            description: `Auto-Audited Milk Sales Summary: ${periodStart} to ${periodEnd} (${aggregateCoopVolume.toFixed(2)}L logged)`
          });
        }
      } else {
        // Fresh Path: Build a new summary entry using system defaults for family use fields
        const newIncomeUuid = crypto.randomUUID();
        const newMilkRecordUuid = crypto.randomUUID();

        await databaseInstance.milk_records.add({
          milk_record_id: newMilkRecordUuid,
          period_start: periodStart,
          period_end: periodEnd,
          milk_sold_liters: aggregateCoopVolume,
          price_per_liter: aggregateCoopGross / aggregateCoopVolume,
          calf_consumption_liters: 0, // Marked as zero until updated via manual quick calculator
          home_per_shift_liters: 0,
          home_consumption_liters: 0,
          total_production_liters: aggregateCoopVolume, // Default match prevents reporting gaps
          sale_price_total: aggregateCoopGross,
          entry_method: 'PDF_Import',
          income_transaction_id: newIncomeUuid
        });

        await databaseInstance.financial_transactions.add({
          transaction_id: newIncomeUuid,
          category: "Income > Milk Sales",
          amount: aggregateCoopGross,
          transaction_date: periodEnd,
          is_auto_generated: true,
          linked_record_id: newMilkRecordUuid
        });
      }

      // 2. Commit granular shift rows to historical verification logs
      for (const singleShiftRow of shiftRecordsArray) {
        await databaseInstance.milk_coop_ledger.put({
          ...singleShiftRow,
          reconciliation_status: 'Audited_Match'
        });
      }
    }
  });
}
```

---

## 5. UI/UX Interaction Design & Logic Flow

When importing statements, the application uses an adaptive loading flow that monitors validation status in the background. If the processing framework runs into data conflicts or alignment errors, it switches the user interface to an automated dispute resolution panel.

```
                  [ Processing Input Document ]
                                │
                                ▼
         ┌─────────────────────────────────────────────┐
         │ Is File-Level Summary Verification Cleared?  │
         └──────────────────────┬──────────────────────┘
                                │
                     ┌──────────┴──────────┐
                     ▼ (No)                ▼ (Yes)
        ┌────────────────────────┐   ┌────────────────────────┐
        │ Open Dispute Resolution │   │ Commit Clean Batch      │
        │ Subsystem Interface   │   │ Directly to Local DB   │
        └────────────────────────┘   └────────────────────────┘
```

### 5.1 Localized Reconciliation Dispute Prompt Block

If the total milk weight from the parsed shift rows doesn't match the summary total printed at the bottom of the statement, the interface blocks database insertion and opens an interactive warning block:

```
+-----------------------------------------------------------------------------+
| ⚠️ Inconsistency Detected: Cooperative Statement Reconciliation Audit Failure |
|                                                                             |
| Extracted Shift Rows Sum: 1574.82 L     Printed Document Summary: 1544.20 L  |
| Variance Discrepancy Margin Flagged: +30.62 Liters Over Target Bound       |
|                                                                             |
| Spoken Gujarati Guidance:                                                   |
| "તમારો દૂધનો રેકોર્ડ મેળ ખાતો નથી. કૃપા કરીને સુધારવા માટે એડિટ બટન દબાવો."  |
|                                                                             |
| [ Trigger Form Reconciliation Editor ]      [ Cancel Import Pipeline Session ]|
+-----------------------------------------------------------------------------+
```

### 5.2 Unified Functional Translation Registry

The verification system references localized notification maps to explain complex accounting mismatches clearly in the user's native language:

```json
{
  "audit_localization_registry": {
    "sold_first_reconciliation_warning": {
      "en": "Imported data includes sales only. Go to form details to specify home use and calf feed values.",
      "hi": "आयातित डेटा में केवल बिक्री शामिल है। घरेलू उपयोग विवरण को मैन्युअल रूप से जोड़ें।",
      "gu": "આયાત કરેલ ડેટામાં ફક્ત વેચાણ શામેલ છે. ઘર વપરાશ અને વાછરડાના દૂધની વિગત અલગથી ઉમેરો."
    },
    "duplicate_p&l_prevention_alert": {
      "en": "Existing records detected for this period. Merging file inputs to protect profit statement summaries.",
      "hi": "इस अवधि के रिकॉर्ड पहले से मौजूद हैं। P&L रिपोर्ट को सुरक्षित रखने के लिए डेटा मर्ज किया जा रहा है।",
      "gu": "આ સમયગાળાના રેકોર્ડ પહેલેથી હાજર છે. નફા-નુકસાનના રિપોર્ટને સાચવવા ડેટા મર્જ કરવામાં આવશે."
    }
  }
}
```

**User**: Integrate sold first mechanism in report important milk recording system.

**Gemini**:

# TECHNICAL SPECIFICATION & PRODUCT REQUIREMENTS DOCUMENT (PRD) UPDATE

**Module Identifier:** `MILK-PDF-S1ST`
**System Module Title:** Report Ingestion Subsystem Integration with Sold-First Allocation Framework
**Document Context:** Dairy Sathi Core Subsystem Evolution (Baseline v11.4.6)
**Schema Implementation Baseline:** Version Baseline v3.4.0 (Extended NoSQL Relational Object Mapping Matrix)
**Target Platform Stack:** Decentralized Edge-Heavy Client Framework (React 19, Vite 6+, Dexie.js 4.4+, Zustand v5.0+, Zod v4.4+, Tailwind CSS 4.0 Oxide Engine)
**JavaScript Performance Policy:** Bundle Size Budget Restrictions: **EXPLICITLY DISABLED** (Heavy Client Edge Computation Paradigm)
**Document Status:** Approved Production Baseline Architecture

---

## 1. Executive Summary & Architectural Paradigm

### 1.1 Core Objective

The `MILK-PDF-S1ST` engine bridges the gap between raw data parsed from dairy cooperative statements (`MILK-PDF-IMP`) and Dairy Sathi’s core **Sold-First Milk Allocation Method**.

While standard cooperative report files contain only the transaction logs for milk delivered to the society collector, Dairy Sathi’s biological intelligence tracking models (such as lactation curve render engines and herd efficiency analytics dashboards) require total biological production figures to remain accurate:

$$
\text{Total Production} = \text{Milk Sold} + \text{Calf Feed} + \text{Home Use} + \text{Waste Spoilage}
$$

### 1.2 The Data-Rot Prevention Strategy

Importing a cooperative statement file without processing it through the Sold-First framework introduces severe data gaps. It records home consumption, calf nutrition metrics, and spillage deltas as `0` or `null`. This corrupts lactation consistency projections and creates false warnings in the herd alerts engine.

To solve this, this module introduces an automated **Reverse-Allocation Hydration Engine**. This engine reconstructs unrecorded farm-level consumption trends during the document processing phase by evaluating active herd demographics and historical farm preferences.

---

## 2. Product Requirements Specification (PRD)

### 2.1 Coexistence & Priority Matrix

Data records inside the local IndexedDB layer use a strict hierarchy based on their generation source. This ensures automated file syncs do not overwrite active real-time data entries.

```
                              [ Data Input Channels ]
                                         │
        ┌────────────────────────────────┴────────────────────────────────┐
        ▼                                                                 ▼
┌──────────────────────────────────────────────┐          ┌──────────────────────────────────────┐
│ Channel A: Manual / Voice Entry              │          │ Channel B: Automated PDF Ingestion   │
│ - Captures real-time on-shed variables       │          │ - Extracts verified society payouts  │
│ - Flags temporary weights & home use metrics │          │ - Logs high-precision quality tests  │
└──────────────────────┬───────────────────────┘          └──────────────────┬───────────────────┘
                       │                                                     │
                       └───────────────────────┬─────────────────────────────┘
                                               │
                                               ▼
                        ┌──────────────────────────────────────────────┐
                        │ Dynamic Reconciliation & Hydration Pipeline  │
                        │ Resolves data overlaps and backfills records │
                        └──────────────────────┬───────────────────────┘
                                               │
                                               ▼
                        ┌──────────────────────────────────────────────┐
                        │ Unified Device Storage Database (IndexedDB)  │
                        └──────────────────────────────────────────────┘
```

- **Financial Rule:** The cooperative statement file operates as the absolute financial authority for milk sales values, unit pricing levels, and lipid fat tests.
- **Biological Rule:** Pre-existing manual logs hold absolute authority over on-farm biological consumption metrics (`home_consumption`, `calf_consumption`). The automated hydration framework acts as a backup system. It estimates and backfills missing consumption values only if a matching entry block does not exist.

### 2.2 Ingestion & Backfill Logic Rules Matrix

- `BR-S1ST-01` **Dynamic Calf Consumption Backfill:** For every day parsed from the document matrix, the system checks the local database for active calves aged 0–90 days. If calves are present and no manual log exists for that day, the engine applies the **Calf Consumption Quick Calculator formula**:

  $$
  \text{Estimated Daily Calf Feed} = \text{Count of Active Calves} \times 2.0\text{ Liters}
  $$
- `BR-S1ST-02` **Household Context Allocation:** If a parsed date range contains no manual home consumption entries, the pipeline reads `user_preferences.home_per_shift_liters` (system default is 2.0L per shift). It automatically populates the session block using this value:

  $$
  \text{Estimated Daily Home Use} = \text{User Home Shift Preference} \times 2 \text{ Shifts}
  $$
- `BR-S1ST-03` **Multi-Pour Accumulation Safeguard:** Cooperative distribution points occasionally record multiple distinct milk pours for a single farmer during a single shift cycle (e.g., if a delivery is split across multiple cans). The system accumulates the total sales values for identical dates and shifts into a single consolidated transaction summary row. This step prevents the system from generating duplicate financial ledger actions.
- `BR-S1ST-04` **Non-Destructive Merge Enforcement:** When importing over existing manual records, the engine must never overwrite or delete previously documented `waste_spoilage_liters` or specific user notes.

---

## 3. Technical Architecture & Database Schema Extensions

### 3.1 Upgraded IndexedDB Data Model (Schema v3.4.0 Baseline)

The data layer uses separate tables to decouple physical milk collection numbers from financial ledger records, protecting database integrity during bulk imports.

```typescript
// Dexie.js Table Registration Profile Definition
export interface IProductionRecord {
  production_id?: string;          // Primary key UUID
  farmer_id: string;               // Foreign relational database anchor link
  record_period_start: string;     // ISO String Date Format: YYYY-MM-DD
  record_period_end: string;       // ISO String Date Format: YYYY-MM-DD
  milk_type: 'C' | 'B';            // C = Cow (Bovine), B = Buffalo (Bubaline)
  milk_sold_liters: number;        // Primary mathematical anchor value
  calf_consumption_liters: number; // Automated calculation backfill property
  home_consumption_liters: number; // Automated calculation backfill property
  waste_spoilage_liters: number;   // Maintained variable tracker
  total_production_liters: number; // Calculated property: Sold + Calf + Home + Waste
  entry_method: 'PDF_Bulk_Import'; 
  batch_correlation_id: string;    // Maps relationship to source import history
  updated_at: number;              // Epoch processing timestamp marker
}

export interface IFinancialTransaction {
  transaction_id: string;          // Primary Key UUID
  farmer_id: string;               // Foreign relational database anchor link
  transaction_type: 'Income';
  category: 'Income > Milk Sales > Dairy Cooperative Sale';
  amount: number;                  // Derived from parsed data: Liters * Rate
  transaction_date: string;        // Tied strictly to the closing date of the period
  description: string;             // Generated localized auditing text line
  linked_record_id: string;        // Relational reference pointing to the production ID
  is_auto_generated: boolean;      // True value locks field mutations on form layers
}
```

---

## 4. Ingestion Core & Validation Pipeline Execution Engine

The validation engine processes parsed text components through nested data checking layers using Zod. This design isolates calculation anomalies before the application updates local system memory.

### 4.1 Zod Strict Business Integration Schema

```typescript
import { z } from 'zod';

export const SoldFirstImportValidationSchema = z.object({
  farmer_id: z.string().uuid(),
  record_period_start: z.string().regex(/^\d{4}-\d{2}-\d{2}$/, "Invalid date format string"),
  record_period_end: z.string().regex(/^\d{4}-\d{2}-\d{2}$/, "Invalid date format string"),
  milk_type: z.enum(['C', 'B']),
  milk_sold_liters: z.number().positive().max(5000.00), // Enforces a safety ceiling for small herds
  price_per_liter: z.number().positive(),
  reported_gross_amount: z.number().positive()
}).refine((data) => {
  const computedGrossRevenue = data.milk_sold_liters * data.price_per_liter;
  const deviationDelta = Math.abs(computedGrossRevenue - data.reported_gross_amount);
  // Rejects the record row if currency deviation exceeds the 5-paise threshold limit
  return deviationDelta <= 0.05;
}, {
  message: "Critical Error: Financial arithmetic mismatch. Row totals deviate from transaction values.",
  path: ['reported_gross_amount']
});
```

### 4.2 Safe Database Transaction & Hydration Routine Script

This engine reads row entries from the PDF document matrix, identifies matching time periods, computes missing on-farm allocation metrics, and commits the records safely to local storage:

```javascript
import { crypto } from '../../utils/CryptoShim';

export async function processAndHydrateSoldFirstPdf(dbInstance, parsedReportDataRows, activeFarmerId) {
  return await dbInstance.transaction('rw', [
    dbInstance.production_records,
    dbInstance.financial_transactions,
    dbInstance.animals,
    dbInstance.user_preferences
  ], async () => {
    
    // Retrieve historical household consumption defaults from system storage settings
    const userPrefs = await dbInstance.user_preferences.get(activeFarmerId);
    const homeDefaultPerShift = userPrefs?.home_per_shift_liters ?? 2.0;

    for (const dataRow of parsedReportDataRows) {
      // Run the row entries through the Zod alphanumeric validation pipeline
      const validationParsed = SoldFirstImportValidationSchema.parse({
        farmer_id: activeFarmerId,
        record_period_start: dataRow.startDate,
        record_period_end: dataRow.endDate,
        milk_type: dataRow.milkType,
        milk_sold_liters: parseFloat(dataRow.liters),
        price_per_liter: parseFloat(dataRow.rate),
        reported_gross_amount: parseFloat(dataRow.amount)
      });

      // Calculate timeline duration metrics for allocation math formulas
      const totalPeriodDaysCount = calculateDateDeltaDays(validationParsed.record_period_start, validationParsed.record_period_end);

      // Check for pre-existing manual database entries for the selected date range
      const existingConflictRecord = await dbInstance.production_records
        .where('record_period_start').equals(validationParsed.record_period_start)
        .and(record => record.record_period_end === validationParsed.record_period_end)
        .first();

      let calculatedCalfNutritionLiters = 0;
      let calculatedHomeConsumptionLiters = 0;
      let preservedWasteSpoilageLiters = 0;

      if (existingConflictRecord) {
        // Safe Merge Path: Retain existing verified manual entries for farm-level usage
        calculatedCalfNutritionLiters = existingConflictRecord.calf_consumption_liters;
        calculatedHomeConsumptionLiters = existingConflictRecord.home_consumption_liters;
        preservedWasteSpoilageLiters = existingConflictRecord.waste_spoilage_liters;
      } else {
        // Fallback Hydration Path: Reconstruct values by evaluating active farm demographics
        const activeCalvesInPeriodCount = await dbInstance.animals
          .where('age_days').between(0, 90, true, true)
          .and(animal => animal.status === 'Active')
          .count();

        calculatedCalfNutritionLiters = activeCalvesInPeriodCount * 2.0 * totalPeriodDaysCount;
        calculatedHomeConsumptionLiters = homeDefaultPerShift * 2 * totalPeriodDaysCount;
        preservedWasteSpoilageLiters = 0.0;
      }

      // Compute total biological yield from reconstituted parameters
      const totalBiologicalYieldLiters = 
        validationParsed.milk_sold_liters + 
        calculatedCalfNutritionLiters + 
        calculatedHomeConsumptionLiters + 
        preservedWasteSpoilageLiters;

      const continuousBatchUuid = crypto.randomUUID();
      const targetingProductionUuid = existingConflictRecord?.production_id ?? crypto.randomUUID();

      // Write updated values into the production_records data table
      await dbInstance.production_records.put({
        production_id: targetingProductionUuid,
        farmer_id: activeFarmerId,
        record_period_start: validationParsed.record_period_start,
        record_period_end: validationParsed.record_period_end,
        milk_type: validationParsed.milk_type,
        milk_sold_liters: validationParsed.milk_sold_liters,
        calf_consumption_liters: calculatedCalfNutritionLiters,
        home_consumption_liters: calculatedHomeConsumptionLiters,
        waste_spoilage_liters: preservedWasteSpoilageLiters,
        total_production_liters: totalBiologicalYieldLiters,
        entry_method: 'PDF_Bulk_Import',
        batch_correlation_id: continuousBatchUuid,
        updated_at: Date.now()
      });

      // Update the financial ledger records to match verified statement payouts
      const linkedFinancialTransactionUuid = existingConflictRecord?.income_transaction_id ?? crypto.randomUUID();
      
      await dbInstance.financial_transactions.put({
        transaction_id: linkedFinancialTransactionUuid,
        farmer_id: activeFarmerId,
        transaction_type: 'Income',
        category: 'Income > Milk Sales > Dairy Cooperative Sale',
        amount: validationParsed.reported_gross_amount,
        transaction_date: validationParsed.record_period_end,
        description: `Auto-Audited Milk Sales: Block ${validationParsed.record_period_start} to ${validationParsed.record_period_end} (${validationParsed.milk_sold_liters}L Ingested)`,
        linked_record_id: targetingProductionUuid,
        is_auto_generated: true
      });
    }
  });
}
```

---

## 5. Field-First User Interface (UI) Specification

The interface workspace displays the results of the reverse-allocation engine clearly before changes are saved down to the device.

```
+-----------------------------------------------------------------------+
| [<-] Review Import Framework (અહેવાલ સમીક્ષા)                           |
+-----------------------------------------------------------------------+
| File Source Mapped: MonthWiseReport_2026-2027.pdf                     |
|                                                                       |
| ┌───────────────────────────────────────────────────────────────────┐ |
| │ 🥛 Sold-First Re-Allocation Hydration Summary Summary Log       │ |
| ├───────────────────────────────────────────────────────────────────┤ |
| │ Total Cooperative Sales Volume Ingested: 1,574.82 L              │ |
| │ Reconstructed Herd Calf Consumption:     240.00 L                 │ |
| │ Estimated Family Home Consumption:       120.00 L                 │ |
| ├───────────────────────────────────────────────────────────────────┤ |
| │ Calculated Herd Biological Yield:        1,934.82 L               │ |
| └───────────────────────────────────────────────────────────────────┘ |
|                                                                       |
| [Tab: Attention Needed]                    [Tab: Verified Clear Queue]|
|                                                                       |
| ⚡ Automated Allocation Mapping Preview Grid Logs:                     |
|                                                                       |
| ┌───────────────────────────────────────────────────────────────────┐ |
| │ Block Timeline Frame: 01-06-2026 to 15-06-2026                    │ |
| │ Ingested Sales Value: 750.40 L  ──► Computed Payout: ₹26,796.78   │ |
| │                                                                     │ |
| │ ℹ️ Allocation Balance Summary Context Box:                          │ |
| │ "Manual entries missing for this window. Reconstructed +120.00L   │ |
| │ for Calf Nutrition and +60.00L for Family Household Consumption   │ |
| │ based on active livestock logs on those operational dates."        │ |
| │                                                                     │ |
| │ [ Button Input Sheet: Modify Allocation Parameters Manually ]     │ |
| └───────────────────────────────────────────────────────────────────┘ |
|                                                                       |
| +-------------------------------------------------------------------+ |
| |        BUTTON ACTION: COMMIT CLEAN SYNCHRONIZED RECORDS           | |
| +-------------------------------------------------------------------+ |
+-----------------------------------------------------------------------+
```

### 5.1 Interactive UI Component Properties

- **Volumetric Preview Box Design:** Placed within an accessibility-focused modal card. Displays the balance breakdown clearly, contrasting extracted sales values with calculated consumption variables.
- **The Ingestion Correction Form Sheet:** Tapping the manual parameters option opens a full-screen editing form. Input blocks include large numeric up-down selectors with a structural height of **60dp** to ensure effortless text changes in demanding farm environments.

---

## 6. Vernacular Localization Mapping Reference

The verification system references localized notification maps to explain complex accounting mismatches clearly in the user's native language:

```json
{
  "sold_first_localization_registry": {
    "hydration_advisory_banner": {
      "en": "Cooperative reports track milk sales data only. Dairy Sathi backfilled missing local consumption numbers using your active herd profile data.",
      "hi": "सहकारी रिपोर्ट केवल दूध बिक्री को ट्रैक करती है। डेयरी साथी ने आपके पशु डेटा का उपयोग करके घरेलू खपत विवरण को स्वचालित रूप से जोड़ दिया है।",
      "gu": "ડેરી રિપોર્ટ ફક્ત વેચાણ ટ્રેક કરે છે. ડેરી સાથીએ તમારા પશુઓના રેકોર્ડ પરથી ઘર વપરાશ અને પશુ આહારની વિગત પૂર્તતા કરી દીધી છે."
    },
    "income_overwrite_advisory": {
      "en": "This import updates existing entries for this period, overwriting estimated pricing data to lock in official cooperative totals.",
      "hi": "यह आयात इस अवधि के पुराने रिकॉर्ड को अपडेट करेगा, जिससे अनुमानित मूल्य डेटा आधिकारिक सहकारी आंकड़ों में बदल जाएगा।",
      "gu": "આ અપલોડ તમારા જૂના રેકોર્ડને સુધારશે, અને અંદાજિત કિંમતને બદલે સરકારી મંડળીના સાચા આંકડા સેવ કરશે."
    }
  }
}
```

**User**: Now write complete details final technical specifications for this particular feature as discussed in this conversation.

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION & PRODUCT REQUIREMENTS DOCUMENT (PRD)

**Module Identifier:** `MILK-PDF-S1ST-INTEGRATED`
**System Module Title:** Automated Coordinate-Based PDF Report Ingestion, Sold-First Allocation Hydration, and Manual Recording Coexistence Subsystem
**Ecosystem Layer:** Core Operational Client Modules / Production Ledgers & Financial Synchronization Pipelines
**Document Context:** Dairy Sathi Functional System Architecture Evolution (Baseline v11.4.6 Lifecycle)
**Schema Implementation Baseline:** Version Baseline v3.4.0 (Extended NoSQL Relational Object Mapping Matrix)
**Target Platform Stack:** Decentralized Edge-Heavy Client Framework (React 19, Vite 6+, Dexie.js 4.4+, Zustand v5.0+, Zod z4.4+, date-fns v4.0+, Tailwind CSS 4.0 Oxide Engine)
**Native Sandboxing Wrapper:** Android API Level 26–35 Custom Chrome Custom Tabs / Native JS-Bridge WebView
**JavaScript Performance Policy:** Bundle Size Budget Restrictions: **EXPLICITLY DISABLED** (Heavy Client Edge Computation Paradigm)
**Document Status:** Approved Production Baseline Architecture

---

## 1. Executive Summary & System Lifecycle Architecture

### 1.1 Scope & Vision

The `MILK-PDF-S1ST-INTEGRATED` module represents the production blueprint for the coexistence of automatic data extraction from cooperative society statement files and manual milking logs inside the Dairy Sathi Progressive Web Application (PWA).

This module does **NOT** phase out the existing real-time, voice-first, or form-driven record workflows designed for daily operation inside the milking shed. Instead, it serves as an enterprise-grade companion data ingestion layer. This subsystem minimizes manual transcription overhead, backfills historical performance trends, and runs structural mathematical audits against official dairy society accounting files.

### 1.2 Systemic Coexistence Paradigm

In rural dairy logistics across Gujarat, production metrics are gathered at two distinct touchpoints: inside the farmer's milking barn (on-shed estimations) and at the village cooperative collection node (verified society returns). This module handles data streams from both collection environments using clear system priorities:

- **The Financial Authority Rule:** Digital PDF statements generated by cooperative collection points function as the absolute truth for verified sales values, per-unit market rates, and official fat/SNF quality metrics.
- **The Biological Authority Rule:** Pre-existing manual logs hold absolute authority over on-farm usage values (milk retained for household nutrition, calf feeding allocations, and localized waste spoilage). Automated background systems estimate and backfill missing data elements only if matching manual entries are absent for that specific session.

### 1.3 End-to-End System Ingestion Lifecycle Map

```
  [ Farmer Taps Import Icon in Header Bar ]
                      │
                      ▼
   [ Launch Native File Picker Layer Intent ]
                      │
                      ▼ (Async ArrayBuffer Stream Ingestion)
   [ Load Document Payload into Device Cache Memory ]
                      │
                      ▼ (Transfer ArrayBuffer Ownership via postMessage)
   [ Spawn Multi-Threaded Local Web Worker Sandbox ]
                      │
                      ▼ (Execute Canvas Vector Coordinate Extraction Loop)
   [ Group Text Items by Y-Centerlines & Sort Rows Left-to-Right via X-Ascending ]
                      │
                      ▼ (Alphanumeric Pattern Filtering Check Gate)
   [ Filter Rows via Regular Expression Signature: /^\d{2}-\d{2}-\d{4}$/ ]
                      │
                      ▼
  ┌─────────────────────────────────────────────────────────┐
  │ Execute Multi-Tier Structural Validation Framework Core  │
  ├─────────────────────────────────────────────────────────┤
  │ Tier 1: Column Blueprint Layout Check (Exactly 7 Cells) │
  │ Tier 2: Conditional Breed Property Biological Validation│
  │ Tier 3: Row Math Audit Matrix (Volume × Rate = Payout)   │
  └───────────────────────────┬─────────────────────────────┘
                              │
                    ┌─────────┴─────────┐
                    ▼ (Validation Pass) ▼ (Anomalies / Errors Found)
         ┌─────────────────────┐   ┌─────────────────────────────┐
         │ Trigger Sold-First  │   │ Handoff Execution Pipeline  │
         │ Reverse-Allocation  │   │ Redirect to Review Sheet UI │
         │ Hydration Subsystem │   └──────────────┬──────────────┘
         └──────────┬──────────┘                  │
                    │                             ▼ (User Fixed / Overrode)
                    └─────────────────────────────┘
                                  │
                                  ▼
         ┌──────────────────────────────────────────────┐
         │ Open Atomic Dexie.js Database Storage Tunnel │
         ├──────────────────────────────────────────────┤
         │ Table 1: Put Batch Log -> milk_import_batches│
         │ Table 2: Put Shift Rows -> milk_coop_ledger  │
         │ Table 3: Put Yield Data -> production_records│
         └──────────────────────┬───────────────────────┘
                                  │
                                  ▼
         [ Trigger Reactive State Reset & UI Dashboard Re-Render ]
```

---

## 2. Database Schema & Relational Blueprint (Schema v3.4.0 Baseline)

The underlying storage infrastructure scales up from the v3.2.0 foundation. It registers new schema definitions inside IndexedDB via the Dexie.js initialization configuration layer, splitting transactional sales figures from physical on-farm production log rows.

### 2.1 Dexie.js Infrastructure Store Manifest Configuration

```javascript
// Local Persistence Database Context Initializer Baseline Configuration
import Dexie from 'dexie';

const db = new Dexie('DairySathiStorageBaseline');

// Version 4 Schema Definition maps the Baseline v3.4.0 Data Structures
db.version(4).stores({
  farmers: 'id, local_coop_id, sync_status',
  animals: 'id, tag_number, species, production_stage, health_status',
  production_records: 'production_id, farmer_id, record_period_start, record_period_end, milk_type, batch_correlation_id',
  milk_coop_ledger: 'id, farmer_id, pour_date, pour_shift, [pour_date+pour_shift], import_batch_id, reconciliation_status',
  milk_import_batches: 'batch_id, farmer_id, file_fingerprint, ingestion_timestamp, reconciliation_status',
  financial_transactions: 'transaction_id, farmer_id, transaction_date, category, linked_record_id'
});

export { db };
```

### 2.2 System Data Types & Object Interface Blueprints

#### 1. Table Object Store Definition: `milk_import_batches`

Maintains audit logging structures for each distinct statement document processed by the client application.

```typescript
export interface IMilkImportBatch {
  batch_id: string;                // Cryptographic UUID Primary Key
  farmer_id: string;               // Foreign relation link tracking user account
  file_name_source: string;        // Absolute string logging origin file descriptor
  file_fingerprint: string;       // Unique SHA-256 hash preventing duplicate file parsing sessions
  ingestion_timestamp: number;     // Unix epoch millisecond recording timeline marker
  total_parsed_rows_count: number; // Quantitative check sum tracking valid processed entities
  sum_aggregate_volume: number;    // Floating point summation tracking raw liquid weight processed
  sum_aggregate_amount: number;   // Absolute financial valuation tracking statement payout values
  reconciliation_status: 'Matched_Success' | 'Variance_Warning' | 'Critical_Math_Error';
  unresolved_error_log_array: string[]; // Error tracking log messages
}
```

#### 2. Table Object Store Definition: `milk_coop_ledger`

Logs historical transaction rows for single milking shift deliveries.

```typescript
export interface IMilkCoopLedger {
  id?: number;                     // Autoincrement internal system row index value
  farmer_id: string;               // Relational structural mapping link string
  pour_date: string;               // Normalized system tracking calendar string: YYYY-MM-DD
  pour_shift: 'M' | 'E';           // Shift indicator enumeration token (M = Morning, E = Evening)
  registered_liters: number;       // High-precision volume floating point measurement value
  recorded_fat: number;            // Monitored component value element tracking lipid density
  recorded_snf: number;            // Monitored component value tracking solids-not-fat density
  unit_rate_applied: number;       // Cooperative pricing value metric index used per liter
  gross_payout_amount: number;     // Absolute gross monetary ledger return column valuation
  import_batch_id: string;         // Relational reference pointing to origin tracking bundle object
  reconciliation_status: 'Audited_Match' | 'Manual_Override_Warning' | 'Disputed_Mismatch';
}
```

#### 3. Table Object Store Definition: `production_records`

A structural data table created to unify physical on-farm production metrics. This mapping layer prevents analytical reporting errors when manual logs match automated PDF statement items.

```typescript
export interface IProductionRecord {
  production_id: string;           // Cryptographic UUID Primary Key
  farmer_id: string;               // Foreign relational database structural anchor link
  record_period_start: string;     // ISO String Date Format tracking baseline window: YYYY-MM-DD
  record_period_end: string;       // ISO String Date Format tracking closing timeline: YYYY-MM-DD
  milk_type: 'C' | 'B';            // Animal breed category flag (C = Cow Bovine, B = Buffalo Bubaline)
  milk_sold_liters: number;        // Primary parameter logging absolute collection weight
  calf_consumption_liters: number; // Metric tracking volume consumed by calves on-site
  home_consumption_liters: number; // Metric tracking volume retained for household consumption
  waste_spoilage_liters: number;   // Parameter logging material loss data points
  total_production_liters: number; // Summary math field: Sold + Calf + Home + Waste
  entry_method: 'Manual_Form' | 'Voice_Intent' | 'PDF_Bulk_Import';
  batch_correlation_id: string;    // Relation link tying record to source tracking bundle mapping
  updated_at: number;              // Unix epoch tracking background persistence adjustments
}
```

#### 4. Table Object Store Definition: `financial_transactions`

Maintains the farm's central ledger data, cleanly splitting automated billing events from user-entered cost logs.

```typescript
export interface IFinancialTransaction {
  transaction_id: string;          // Cryptographic UUID Primary Key
  farmer_id: string;               // Foreign database structural relation anchor link
  transaction_type: 'Income' | 'Expense' | 'Liability';
  category: string;                // Enforces path patterns: "Income > Milk Sales > Cooperative"
  amount: number;                  // Absolute monetary decimal balance asset value (INR precision)
  transaction_date: string;        // Timeline target mapping index string format: YYYY-MM-DD
  description: string;             // Generated localized statement parsing reference text
  linked_record_id: string;        // Relational reference pointer linking item to production ID
  is_auto_generated: boolean;      // System toggle locking mutations on user interface form views
}
```

---

## 3. Client-Side Geometry Extraction Subsystem (Web Worker Integration)

To preserve the zero-cost architecture mandate and guarantee sub-2-second operation on budget devices without cellular internet connectivity, document processing runs completely on the device client edge.

Tabular cells are reconstructed from the vector statement file by tracking the raw horizontal and vertical spatial placement matrix coordinates of individual text character tokens.

### 3.1 Worker Infrastructure Initialization Layer: `pdfIngestion.worker.js`

```javascript
// High-Performance Multi-Threaded Vector Parsing Sandbox Core Engine Execution Script
import * as pdfjsLib from 'pdfjs-dist/build/pdf';

pdfjsLib.GlobalWorkerOptions.workerSrc = './pdf.worker.js';

self.onmessage = async function (event) {
  const { arrayBufferPayload } = event.data;
  
  try {
    const tableDataResultMatrix = await executeInternalMatrixExtraction(arrayBufferPayload);
    self.postMessage({ status: 'SUCCESS', dataMatrix: tableDataResultMatrix });
  } catch (errorInstance) {
    self.postMessage({ status: 'ERROR', message: errorInstance.message });
  }
};

/**
 * Extracts character strings from raw vector streams using spatial positioning matrices.
 * Rebuilds structural row-and-column layout arrays.
 * @param {ArrayBuffer} buffer Binary array allocation mapping the uploaded source asset.
 */
async function executeInternalMatrixExtraction(buffer) {
  const loadingTask = pdfjsLib.getDocument({ data: buffer });
  const doc = await loadingTask.promise;
  const processedMatrixCollection = [];
  
  const VERTICAL_ALIGNMENT_PROXIMITY_LIMIT_PX = 3.0; // Captures pixel printing shifts

  for (let pageNumber = 1; pageNum <= doc.numPages; pageNumber++) {
    const pageInstance = await doc.getPage(pageNumber);
    const textSnapshot = await pageInstance.getTextContent();
    const coordinateRowMap = {};

    textSnapshot.items.forEach((itemToken) => {
      const fieldTextPayload = itemToken.str.trim();
      if (!fieldTextPayload) return; // Skip structural whitespace blocks

      // Transform matrix indexes mapping layout orientation geometries
      const transformX = itemToken.transform[4]; // Absolute horizontal starting column position
      const transformY = itemToken.transform[5]; // Absolute vertical row axis baseline position

      // Group elements into distinct rows using centerline delta evaluations
      let matchedYKey = Object.keys(coordinateRowMap).find(
        (existingY) => Math.abs(parseFloat(existingY) - transformY) <= VERTICAL_ALIGNMENT_PROXIMITY_LIMIT_PX
      );

      if (!matchedYKey) {
        matchedYKey = transformY.toString();
        coordinateRowMap[matchedYKey] = [];
      }

      coordinateRowMap[matchedYKey].push({
        text: fieldTextPayload,
        xPos: transformX
      });
    });

    // Reconstruct page rows from top to bottom (PDF Y-plane dimensions rise upwards)
    const sortedVerticalKeys = Object.keys(coordinateRowMap).sort(
      (alpha, beta) => parseFloat(beta) - parseFloat(alpha)
    );

    sortedVerticalKeys.forEach((yKey) => {
      // Realign displaced text segments horizontally from left to right (X ascending order)
      const orderedLineCells = coordinateRowMap[yKey]
        .sort((elementA, elementB) => elementA.xPos - elementB.xPos)
        .map((sortedItem) => sortedItem.text);

      processedMatrixCollection.push(orderedLineCells);
    });
  }

  return normalizeAndPurgeExtractedMatrix(processedMatrixCollection);
}

/**
 * Filters out metadata headers, column descriptions, and white-space breaks.
 * Keeps only row objects that contain operational data log formats.
 * @param {Array<Array<string>>} rawMatrix Collections containing all parsed characters.
 */
function normalizeAndPurgeExtractedMatrix(rawMatrix) {
  // Enforces structural signature detection matching local calendar layouts
  const INDIAN_DATE_REGEX_PATTERN = /^\d{2}-\d{2}-\d{4}$/;
  
  return rawMatrix.filter((rowLineArray) => {
    if (rowLineArray.length === 0) return false;
    const cleanLeadingCell = rowLineArray[0].trim();
    // Validate if row contains transaction data by matching the leading cell date value
    return INDIAN_DATE_REGEX_PATTERN.test(cleanLeadingCell);
  });
}
```

---

## 4. Sold-First Reverse Allocation & Invariant Hydration Subsystem

The reverse allocation engine processes parsed co-op records to recalculate total on-farm production metrics. This step balances transaction entries across the app's analytical reporting modules.

### 4.1 Safe Allocation Logic Operations

```
                   [ Read Row Session Data Payload Block ]
                                      │
                                      ▼
             ┌──────────────────────────────────────────────────┐
             │ Check Database for Existing Manual Session Entries│
             └────────────────────────┬─────────────────────────┘
                                      │
                 ┌────────────────────┴────────────────────┐
                 ▼ (Manual Summary Found)                  ▼ (No Local Record Exists)
┌────────────────────────────────────────┐   ┌────────────────────────────────────────┐
│ Safe Merge Path Activation:            │   │ Fallback Estimation Hydration Path:    │
│ Keep verified manual values for home   │   │ Read herd parameters to automatically   │
│ consumption and calf nutrition logs.   │   │ estimate missing local usage values.   │
└────────────────┬───────────────────────┘   └────────────────┬───────────────────────┘
                 │                                            │
                 └────────────────────┬───────────────────────┘
                                      │
                                      ▼
             ┌──────────────────────────────────────────────────┐
             │ Add Verified Co-Op Sales Metrics to Log Vector   │
             ├──────────────────────────────────────────────────┤
             │ Compute Dynamic Biological Production Summary:    │
             │ Total Yield = Sold + Calf Feed + Home Use + Waste│
             └────────────────────────┬─────────────────────────┘
                                      │
                                      ▼
             [ Execute Atomic Dexie Put Inbound Synchronization Queue ]
```

### 4.2 Comprehensive Ingest Transaction Script Implementation

```javascript
import { db } from '../database/DexieInfrastructureStore';

/**
 * Commits parsed co-op text rows to storage without overwriting manually logged on-farm usage values.
 * Runs a reverse-allocation hydration loop to calculate total biological yields.
 * @param {string} farmerId Target account reference tracking relationship maps.
 * @param {Array<object>} verifiedParsedRows Data row objects passing structural verification checks.
 * @param {object} fileMetadata Reference properties detailing origin file metrics.
 */
export async function executeIntegratedSoldFirstIngestion(farmerId, verifiedParsedRows, fileMetadata) {
  return await db.transaction('rw', [
    db.production_records,
    db.milk_coop_ledger,
    db.financial_transactions,
    db.animals
  ], async () => {
    
    const uniqueImportBatchUuid = crypto.randomUUID();
    let accumulatedWeightLiters = 0;
    let accumulatedRevenueInr = 0;

    // Retrieve historical household consumption configurations from system preference tables
    const farmPreferences = await db.user_preferences.get(farmerId);
    const homeDefaultVolumePerShift = farmPreferences?.home_per_shift_liters ?? 2.0;

    // Loop through individual shift transaction arrays sequentially
    for (const shiftRow of verifiedParsedRows) {
      // Re-map internal string calendar variables to standard sorting keys (YYYY-MM-DD)
      const parsedIsoDateString = convertIndianDateToIso(shiftRow.date); 
      
      // Calculate dynamic calf feed adjustments by querying active livestock counters on that day
      const activeCalvesCount = await db.animals
        .where('age_days').between(0, 90, true, true)
        .and(animal => animal.status === 'Active' && animal.farm_id === farmerId)
        .count();

      // Check for pre-existing manual database records matching this session window
      const preExistingMilkingLog = await db.production_records
        .where('record_period_start').equals(parsedIsoDateString)
        .and(record => record.record_period_end === parsedIsoDateString && record.milk_type === shiftRow.milkType)
        .first();

      let targetCalfConsumptionValue = 0;
      let targetHomeConsumptionValue = 0;
      let targetWasteSpoilageValue = 0;

      if (preExistingMilkingLog) {
        // Safe Merge Path: Retain the farmer's manually verified on-farm metrics
        targetCalfConsumptionValue = preExistingMilkingLog.calf_consumption_liters;
        targetHomeConsumptionValue = preExistingMilkingLog.home_consumption_liters;
        targetWasteSpoilageValue = preExistingMilkingLog.waste_spoilage_liters;
      } else {
        // Fallback Hydration Path: Estimate values using default herd formulas
        targetCalfConsumptionValue = activeCalvesCount * 2.0; // 2 Liters allocated per active calf per day
        targetHomeConsumptionValue = homeDefaultVolumePerShift;
        targetWasteSpoilageValue = 0.0;
      }

      // Reconstruct total physical yield using the integrated allocation formula
      const consolidatedBiologicalVolumeYield = 
        shiftRow.liters + 
        targetCalfConsumptionValue + 
        targetHomeConsumptionValue + 
        targetWasteSpoilageValue;

      const targetingProductionUuid = preExistingMilkingLog?.production_id ?? crypto.randomUUID();

      // 1. Commit synchronized details into the unified production records ledger
      await db.production_records.put({
        production_id: targetingProductionUuid,
        farmer_id: farmerId,
        record_period_start: parsedIsoDateString,
        record_period_end: parsedIsoDateString,
        milk_type: shiftRow.milkType,
        milk_sold_liters: shiftRow.liters,
        calf_consumption_liters: targetCalfConsumptionValue,
        home_consumption_liters: targetHomeConsumptionValue,
        waste_spoilage_liters: targetWasteSpoilageValue,
        total_production_liters: consolidatedBiologicalVolumeYield,
        entry_method: 'PDF_Bulk_Import',
        batch_correlation_id: uniqueImportBatchUuid,
        updated_at: Date.now()
      });

      // 2. Clear duplicate sales items and write granular rows into verification tracking tables
      await db.milk_coop_ledger.put({
        farmer_id: farmerId,
        pour_date: parsedIsoDateString,
        pour_shift: shiftRow.shift,
        registered_liters: shiftRow.liters,
        recorded_fat: shiftRow.fat,
        recorded_snf: shiftRow.snf,
        unit_rate_applied: shiftRow.rate,
        gross_payout_amount: shiftRow.amount,
        import_batch_id: uniqueImportBatchUuid,
        reconciliation_status: 'Audited_Match'
      });

      // 3. Update financial entries to clear outdated estimations and lock in verified payouts
      const associatedTransactionUuid = preExistingMilkingLog?.income_transaction_id ?? crypto.randomUUID();
      
      await db.financial_transactions.put({
        transaction_id: associatedTransactionUuid,
        farmer_id: farmerId,
        transaction_type: 'Income',
        category: 'Income > Milk Sales > Dairy Cooperative Sale',
        amount: shiftRow.amount,
        transaction_date: parsedIsoDateString,
        description: `Auto-Audited Milk Shift Payment Log: ${shiftRow.date} | Shift: ${shiftRow.shift} (${shiftRow.liters}L Ingested)`,
        linked_record_id: targetingProductionUuid,
        is_auto_generated: true
      });

      accumulatedWeightLiters += shiftRow.liters;
      accumulatedRevenueInr += shiftRow.amount;
    }

    // 4. Finalize the import process by committing a global batch validation token
    await db.milk_import_batches.put({
      batch_id: uniqueImportBatchUuid,
      farmer_id: farmerId,
      file_name_source: fileMetadata.name,
      file_fingerprint: fileMetadata.fingerprint,
      ingestion_timestamp: Date.now(),
      total_parsed_rows_count: verifiedParsedRows.length,
      sum_aggregate_volume: accumulatedWeightLiters,
      sum_aggregate_amount: accumulatedRevenueInr,
      reconciliation_status: 'Matched_Success',
      unresolved_error_log_array: []
    });
  });
}

function convertIndianDateToIso(dateString) {
  // Converts DD-MM-YYYY format to browser-sortable YYYY-MM-DD compliance layouts
  const splitSegments = dateString.split('-');
  return `${splitSegments[2]}-${splitSegments[1]}-${splitSegments[0]}`;
}
```

---

## 5. Multi-Tier Operational Validation Framework Core

To prevent system bugs and catch structural text shifting or data corruption before database injection occurs, the system passes parsed data streams through strict validation filters.

```typescript
import { z } from 'zod';

// Tier 1: Alphanumeric Blueprint Structural Evaluation Model
export const RawRowCellConstraintSchema = z.array(z.string().trim()).length(7, {
  message: "Cell blueprint violation error tracking: Line item does not contain exactly 7 expected data cells"
});

// Tier 2 & 3: Biological Boundary Maps & Currency Calculus Constraints Engine
export const IntegratedShiftAuditValidator = z.object({
  date: z.string().regex(/^\d{2}-\d{2}-\d{4}$/, "Invalid date signature layout string structural mapping"),
  shift: z.enum(['M', 'E']),
  milkType: z.enum(['C', 'B']), // Cow (Bovine) or Buffalo (Bubaline) species key definitions
  liters: z.number().positive().max(150.00, "Volumetric weight threshold error: Session volume exceeds herd delivery caps"),
  fat: z.number().positive(),
  snf: z.number().positive(),
  rate: z.number().positive(),
  amount: z.number().positive()
}).superRefine((dataPayload, contextToken) => {
  // 1. Breed-Specific Biological Quality Matrix Verification
  const limits = dataPayload.milkType === 'C' 
    ? { fatMin: 3.0, fatMax: 5.5, snfMin: 8.0, snfMax: 9.5 }   // Cow physiological rules
    : { fatMin: 5.5, fatMax: 12.0, snfMin: 8.5, snfMax: 11.0 }; // Buffalo physiological rules

  if (dataPayload.fat < limits.fatMin || dataPayload.fat > limits.fatMax) {
    contextToken.addIssue({
      code: z.ZodIssueCode.custom,
      message: `Biological parameter drift error: ${dataPayload.fat}% Fat concentration is anomalous for species configuration ${dataPayload.milkType}`,
      path: ['fat']
    });
  }

  if (dataPayload.snf < limits.snfMin || dataPayload.snf > limits.snfMax) {
    contextToken.addIssue({
      code: z.ZodIssueCode.custom,
      message: `Biological parameter drift error: ${dataPayload.snf}% SNF value tracks outside standard bounds for species selection ${dataPayload.milkType}`,
      path: ['snf']
    });
  }

  // 2. Financial Arithmetic Discrepancy Invariance Checks
  const calculatedGrossRowPayment = dataPayload.liters * dataPayload.rate;
  const varianceDeviationDelta = Math.abs(calculatedGrossRowPayment - dataPayload.amount);

  if (varianceDeviationDelta > 0.05) { // Hard-coded currency audit threshold check (5 paise allowance)
    contextToken.addIssue({
      code: z.ZodIssueCode.custom,
      message: `Critical Accounting Discrepancy Margin Flagged: Computed statement evaluation (${calculatedGrossRowPayment.toFixed(2)}) deviates from row values (${dataPayload.amount.toFixed(2)}) outside tolerances`,
      path: ['amount']
    });
  }
});
```

---

## 6. Field-First Interface & Interaction Specification

The user interface options are built around high-contrast typography and large interactive card layouts optimized for demanding dairy farm environments.

### 6.1 Unified Screen Navigation & Execution State Router

The import feature maps to a dedicated icon inside the top navigation bar of the primary Milk Records screen (`/records/milk`). This layout avoids deep multi-nested menu pathways, providing instant tool access.

```
[Dashboard Interface Shell Home View]
                 │
                 ▼ (User Clicks "Milk Records" Side Navigation Item Line)
     [ Milk Records Screen Layout View: /records/milk ]
                 │
                 ▼ (User Taps Document Icon in Top-Right Action Header Bar)
  [ Launch Native Device File Picker Activity Selection Sheets Intent ]
                 │
                 ▼ (Asynchronous Local Parsing Execution State)
┌───────────────────────────────────────────────────────────────────────┐
│ Overlay Component Layer Renders: 8px Blurred Backdrop Mask           │
│ Circular Progress Completion Animation Vector Engine Spinning         │
│ Local Core Phase Progress Strings Logged inside Monospaced Badges:   │
│   - "Reading binary array buffer cache streams..."                    │
│   - "Sorting geometric coordinate alignment planes..."                 │
│   - "Running mathematical currency verification audits..."          │
└──────────────────────────────────┬────────────────────────────────────┘
                                   │
                ┌──────────────────┴──────────────────┐
                ▼ (Any Alert/Discrepancy Flags Raised)▼ (All Matrix Rows Pass Validation)
┌────────────────────────────────────────────────┐  ┌─────────────────────────────────┐
│ Route Path Transition:                         │  │ Direct Atomic Insertion Hook:   │
│ Open Interactive Import Review Screen Component│  │ Commit records and update logs  │
│ Mount High-Contrast Action Form Lists          │  │ Show brief dashboard Toast notification│
└────────────────────────────────────────────────┘  └─────────────────────────────────┘
```

### 6.2 The Persistent Context-Aware Empty State Block

If a calendar month container matches zero entry sets inside IndexedDB, the data grid collapses. The screen layout updates to render an ingestion assistant layout:

```
+-----------------------------------------------------------------------+
| [<-] Milk Records (દૂધના રેકોર્ડ)                      (📄 Import) [:] |
+-----------------------------------------------------------------------+
|                                                                       |
|                     ┌───────────────────────────┐                     |
|                     │     [ Document Icon ]     │                     |
|                     │                           │                     |
|                     │  No Data logged for June  │                     |
|                     │ આ મહિનાનો કોઈ રેકોર્ડ નથી   │                     |
|                     └─────────────┬─────────────┘                     |
|                                   │                                   |
|                                   ▼                                   |
|               +--------------------------------───────+               |
|               |    BUTTON: UPLOAD COOPERATIVE REPORT  |               |
|               |       (અમૂલ દૂધ રિપોર્ટ અપલોડ કરો)       |               |
|               +--------------------------------───────+               |
|                                                                       |
+-----------------------------------------------------------------------+
```

- **Empty State Layout Specifications:**
  - **Visual Asset Rendering:** Displays a document illustration centered vertically on the canvas.
  - \*\* Vernacular Subtitle Typography Alignment:\*\* Set in bold body sizing parameters (**18sp** Noto Sans Gujarati font weight tokens). High-contrast palette ratios exceed **7:1** visibility marks.
  - **Interaction Footprint Target:** The primary button uses an expanded minimum touch container height of **60dp** to simplify single-handed operation in intense sunlight.

### 6.3 Integrated Report Import Review Interface Screen Layout

When row processing raises verification errors or split-pour warnings, the pipeline suspends data saving and presents a detailed validation panel:

```
+-----------------------------------------------------------------------+
| [<-] Review Report Data (અહેવાલ સમીક્ષા)                                |
+-----------------------------------------------------------------------+
| Active Input Reference: DateWiseReport_6_2026.pdf                     |
|                                                                       |
| ┌───────────────────────────────────────────────────────────────────┐ |
| │ 🥛 Sold-First Reverse-Allocation Hydration Summary Dashboard Log   │ |
├───────────────────────────────────────────────────────────────────┤ |
| │ Extracted Statement Deliveries Ingested Sum:  1,574.82 Liters     │ |
| │ Reconstructed Live Calf Nutrition Allocation:   240.00 Liters     │ |
| │ Estimated Household Family Usage Allocation:    120.00 Liters     │ |
| ├───────────────────────────────────────────────────────────────────┤ |
| │ Recalculated Total Herd Biological Production:1,934.82 Liters     │ |
| └───────────────────────────────────────────────────────────────────┘ |
|                                                                       |
|  +-------------------------------------+---------------------------+  |
|  | [!] Action Required (ધ્યાન આપો) [1] |   Ready to Save [59 Rows] |  |
|  +-------------------------------------+---------------------------+  |
|                                                                       |
|  ⚠️ Extracted Shift Delivery Data Warning Log:                          |
|                                                                       |
|  ┌─────────────────────────────────────────────────────────────────┐  |
|  | ▼ Date Index: 14-06-2026 ── Shift Window: Evening Session (E)     |  |
|  |   [!] System Notice: Multiple deliveries recorded for this shift|  |
|  |                                                                 |  |
|  |   ├── Pour 01: 11.25 L  │ Quality: 3.70% Fat │ Return: ₹394.65  |  |
|  |   └── Pour 02: 13.48 L  │ Quality: 3.70% Fat │ Return: ₹474.50  |  |
|  |                                                                 |  |
|  |   ℹ️ Allocation Context Notice:                                  |  |
|  |   \"Manual log values missing. Local system auto-backfilled       |  |
|  |   +2.00L home retention weight based on preferences registry.\"   |  |
|  |                                                                 |  |
|  |   [ Trigger Data Modification Sheet ]    [ Approve Override Row]|  |
|  └─────────────────────────────────────────────────────────────────┘  |
|                                                                       |
| +-------------------------------------------------------------------+ |
| |        STICKY ACTION FOOTER BAR: SAVE VALIDATED BULK ENTRIES       | |
| +-------------------------------------------------------------------+ |
+-----------------------------------------------------------------------+
```

### 6.4 Comprehensive Multilingual Localization Translation Catalog Matrix

The interface system references pre-compiled communication templates to provide clear, localized feedback text and spoken voice suggestions across English, Hindi, and regional Gujarati dialects:

```json
{
  "integrated_import_i18n_registry": {
    "hydration_advisory_banner_text": {
      "en": "Cooperative reports track milk sales data only. Dairy Sathi backfilled missing local consumption numbers using your active herd profile data.",
      "hi": "सहकारी रिपोर्ट केवल दूध बिक्री को ट्रैक करती है। डेयरी साथी ने आपके पशु डेटा का उपयोग करके घरेलू खपत विवरण को स्वचालित रूप से जोड़ दिया है।",
      "gu": "ડેરી રિપોર્ટ ફક્ત વેચાણ ટ્રેક કરે છે. મંડળીના ચોપડે ઘર વપરાશની એન્ટ્રી ન હોય, તેથી ડેરી સાથીએ તમારા પશુઓના રેકોર્ડ પરથી ઘર વપરાશ અને પશુ આહારની વિગત પૂર્તતા કરી દીધી છે."
    },
    "split_pour_nested_accordion_label": {
      "en": "Multiple milk deliveries detected for this shift. Please confirm if this matches your receipt paper.",
      "hi": "एक ही शिफ्ट के लिए कई दूध प्रविष्टियाँ मिली हैं। कृपया अपनी रसीद से जाँच करें।",
      "gu": "એક જ ટાઈમમાં બે વાર દૂધ ભરેલું દેખાય છે. તમારા દૂધની પહોંચ અથવા કાપલી સાથે ચેક કરી લો."
    },
    "critical_financial_math_error_message": {
      "en": "Error: The calculated amount does not match the printed total. Please use the edit button to adjust the values manually.",
      "hi": "त्रुटि: गणना की गई राशि रिपोर्ट से मेल नहीं खाती। कृपया सुधार के लिए एडिट बटन दबाएं।",
      "gu": "ભૂલ છે: લીટર અને ભાવ ગુણ્યા કરતા રકમ કાપલી સાથે મેચ થતી નથી. સુધારવા માટે એડિટ બટન દબાવો."
    }
  }
}
```