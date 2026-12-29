/*
 * Licensed to the Netuno.org under one or more
 * contributor license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The Netuno.org licenses this file to You under the Apache License, Version
 * 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.netuno.tritao.resource;

import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.ss.util.WorkbookUtil;
import org.netuno.library.doc.*;
import org.netuno.proteu.Proteu;
import org.netuno.psamata.Values;
import org.netuno.psamata.io.InputStream;
import org.netuno.psamata.io.OutputStream;
import org.netuno.psamata.io.File;
import org.netuno.tritao.hili.Hili;
import org.netuno.tritao.resource.util.ErrorException;
import org.netuno.tritao.resource.util.FileSystemPath;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * XLS/Excel - Resource
 * @author Eduardo Fonseca Velasques - @eduveks
 */
@Resource(name = "xls")
@LibraryDoc(
        title = "XLS",
        introduction = "Create and read _Excel_ files, with support for both _XLS_ and _XLSX_ files.\n\n"+
                "This feature uses the [Apache POI](https://poi.apache.org/ \"Apache POI\") library.",
        howToUse = @SourceCodeDoc(
                code = "const excel = _xls.create();\n"+
                        "const titles = _val.init()\n"+
                        "    .add(\n"+
                        "        _val.init()\n"+
                        "            .set('value', 'Name')\n"+
                        "    ).add(\n"+
                        "        _val.init()\n"+
                        "            .set('value', 'Age')\n"+
                        "    );\n"+
                        "let endPosition = excel.addDataTable(1, 1, titles)\n" +
                        "const data = _val.init()\n"+
                        "    .add(\n"+
                        "        _val.init()\n"+
                        "            .add(\n"+
                        "                 _val.init()\n"+
                        "                     .set('value', 'John')\n"+
                        "            ).add(\n"+
                        "                 _val.init()\n"+
                        "                     .set('value', 24)\n"+
                        "            )\n"+
                        "    ).add(\n"+
                        "        _val.init()\n"+
                        "            .add(\n"+
                        "                 _val.init()\n"+
                        "                     .set('value', 'Annye')\n"+
                        "            ).add(\n"+
                        "                 _val.init()\n"+
                        "                     .set('value', 22)\n"+
                        "            )\n"+
                        "    );\n"+
                        "endPosition = excel.addDataTable(endPosition.row, 1, data)\n"+
                        "excel.output(\"ages.xls\");"
        )
)
public class XLS extends ResourceBase {

    public Workbook workbook = null;

    public Sheet sheet = null;

    public XLS(Proteu proteu, Hili hili) {
        super(proteu, hili);
    }

    public XLS(Proteu proteu, Hili hili, Workbook workbook, Sheet activeSheet) {
        super(proteu, hili);
        this.workbook = workbook;
        this.sheet = activeSheet;
    }

    @MethodDoc(
            description = "Creates a new Excel document.",
            howToUse = @SourceCodeDoc(code = "const excel = _xls.create();"),
            returnDescription = "New XLS resource instance."
    )
    public XLS create() {
        Workbook workbook = new XSSFWorkbook();
        return new XLS(getProteu(), getHili(), workbook, workbook.createSheet());
    }

    @MethodDoc(
            description = "Creates a new Excel 97-2007 document, in the old format.",
            howToUse = @SourceCodeDoc(code = "const excel = _xls.create2007();"),
            returnDescription = "New XLS resource instance."
    )
    public XLS create2007() {
        Workbook workbook = new HSSFWorkbook();
        return new XLS(getProteu(), getHili(), workbook, workbook.createSheet());
    }

    @MethodDoc(
            description = "Opens an Excel file.",
            parameters = {
                    @ParameterDoc(
                            name = "storage",
                            description = "Storage reference where the file to be opened is located."
                    ),
                    @ParameterDoc(name = "password", description = "File password.")
            },
            returnDescription = "File opened in a new instance of the XLS resource."
    )
    public XLS open(Storage storage, String password) throws IOException {
        Workbook workbook = WorkbookFactory.create(new java.io.File(FileSystemPath.absoluteFromStorage(getProteu(), storage)), password);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    public XLS open(Storage storage) throws IOException {
        Workbook workbook = WorkbookFactory.create(new java.io.File(FileSystemPath.absoluteFromStorage(getProteu(), storage)));
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    @MethodDoc(
            description = "Opens an Excel file.",
            parameters = {
                    @ParameterDoc(name = "file", description = "File of the Excel document type."),
                    @ParameterDoc(name = "password", description = "File password.")
            },
            returnDescription = "File opened in a new instance of the XLS resource."
    )
    public XLS open(File file, String password) throws IOException {
        Workbook workbook = WorkbookFactory.create(new java.io.File(file.getFullPath()), password);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    public XLS open(File file) throws IOException {
        Workbook workbook = WorkbookFactory.create(new java.io.File(file.getFullPath()));
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    @MethodDoc(
            description = "Opens an Excel file.",
            parameters = {
                    @ParameterDoc(name = "input", description = "File data input stream object."),
                    @ParameterDoc(name = "password", description = "File password.")
            },
            returnDescription = "File opened in a new instance of the XLS resource."
    )
    public XLS open(InputStream input, String password) throws IOException {
        Workbook workbook = WorkbookFactory.create(input, password);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    public XLS open(InputStream input) throws IOException {
        Workbook workbook = WorkbookFactory.create(input);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    @MethodDoc(
            description = "Opens an Excel file.",
            parameters = {
                    @ParameterDoc(name = "input", description = "File data input stream object."),
                    @ParameterDoc(name = "password", description = "File password.")
            },
            returnDescription = "File opened in a new instance of the XLS resource."
    )
    public XLS open(java.io.InputStream input, String password) throws IOException {
        Workbook workbook = WorkbookFactory.create(input, password);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    public XLS open(java.io.InputStream input) throws IOException {
        Workbook workbook = WorkbookFactory.create(input);
        return new XLS(getProteu(), getHili(), workbook, workbook.getSheetAt(0));
    }

    @MethodDoc(
            dependency = "create",
            description = "Creates a new Excel document.",
            howToUse = @SourceCodeDoc(code = "const workbook = _xls.create().workbook();"),
            returnDescription = "Gets the workbook."
    )
    public Workbook workbook() {
        return workbook;
    }

    @MethodDoc(
            dependency = "create",
            description = "To obtain the current spreadsheet that is being used to manipulate the data.",
            howToUse = @SourceCodeDoc(code = "const spreadsheet = _xls.create().sheet();"),
            returnDescription = "Gets the current spreadsheet."
    )
    public Sheet sheet() {
        return sheet;
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets the total number of spreadsheets.",
            returnDescription = "The total number of spreadsheets in the document."
    )
    public int getNumberOfSheets() {
        return workbook.getNumberOfSheets();
    }

    @MethodDoc(
            dependency = "create",
            description = "List of all spreadsheets.",
            returnDescription = "All existing spreadsheets in the document."
    )
    public List<Sheet> getAllSheets() {
        Iterator<Sheet> sheetIterator = workbook.sheetIterator();
        List<Sheet> sheets = new ArrayList<>();
        while (sheetIterator.hasNext()) {
            sheets.add(sheetIterator.next());
        }
        return sheets;
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets the spreadsheet by name.",
            parameters = @ParameterDoc(name = "name", description = "Spreadsheet name."),
            returnDescription = "Spreadsheet corresponding to the name."
    )
    public Sheet getSheet(String name) {
        return workbook.getSheet(name);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets the spreadsheet by number (index).",
            parameters = @ParameterDoc(name = "index", description = "Spreadsheet number."),
            returnDescription = "Spreadsheet corresponding to the number (index)."
    )
    public Sheet getSheet(int index) {
        return workbook.getSheetAt(index);
    }

    @MethodDoc(
            dependency = "create",
            description = "Creates a new spreadsheet.",
            returnDescription = "Spreadsheet created."
    )
    public Sheet createSheet() {
        this.sheet = workbook.createSheet();
        return this.sheet;
    }

    @MethodDoc(
            dependency = "create",
            description = "Creates a new spreadsheet and defines its name.",
            parameters = @ParameterDoc(name = "name", description = "Spreadsheet name."),
            returnDescription = "Spreadsheet created."
    )
    public Sheet createSheet(String name) {
        this.sheet = workbook.createSheet(name);
        return this.sheet;
    }

    @MethodDoc(
            dependency = "create",
            description = "Sets the spreadsheet that is active.",
            parameters = @ParameterDoc(name = "index", description = "Spreadsheet number."),
            returnDescription = "The current instance of the XLS resource."
    )
    public XLS activeSheet(int index) {
        workbook.setActiveSheet(index);
        this.sheet = workbook.getSheetAt(index);
        return this;
    }

    @MethodDoc(
            dependency = "create",
            description = "Sets the spreadsheet that is active.",
            parameters = @ParameterDoc(name = "sheet", description = "Spreadsheet reference object."),
            returnDescription = "The current instance of the XLS resource."
    )
    public XLS activeSheet(Sheet sheet) {
        if (sheet instanceof XSSFSheet) {
            int i = 0;
            for (Iterator<Sheet> it = workbook.sheetIterator(); it.hasNext();) {
                Sheet _sheet = it.next();
                if (sheet == _sheet) {
                    workbook.setActiveSheet(i);
                }
                i++;
            }
        } else if (sheet instanceof HSSFSheet) {
            ((HSSFSheet)sheet).setActive(true);
        }
        this.sheet = sheet;
        return this;
    }

    @MethodDoc(
            description = "Gets the column reference (letters) based on its numeric position.",
            parameters = @ParameterDoc(name = "index", description = "Column number."),
            returnDescription = "Column reference in letters."
    )
    public String columnReference(int index) {
        return CellReference.convertNumToColString(index);
    }

    @MethodDoc(
            description = "Gets the numeric position of the column based on the letter reference.",
            parameters = @ParameterDoc(name = "index", description = "Column reference in letters."),
            returnDescription = "Numeric position of the column."
    )
    public int columnReference(String index) {
        return CellReference.convertColStringToIndex(index);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets a row from the spreadsheet and if it does not exist then it will be created.",
            parameters = @ParameterDoc(name = "rowIndex", description = "Line number."),
            returnDescription = "Line representation object."
    )
    public Row row(int rowIndex) {
        return row(sheet, rowIndex);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets a row from the spreadsheet and if it does not exist then it will be created.",
            parameters = {
                    @ParameterDoc(name = "sheet", description = "Spreadsheet object."),
                    @ParameterDoc(name = "rowIndex", description = "Line number.")
            },
            returnDescription = "Line representation object."
    )
    public Row row(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        return row;
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets a spreadsheet cell and if it does not exist then it will be created.",
            parameters = {
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number.")
            },
            returnDescription = "Cell representation object."
    )
    public Cell cell(int rowIndex, int colIndex) {
        return cell(sheet, rowIndex, colIndex);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets a spreadsheet cell and if it does not exist then it will be created.",
            parameters = {
                    @ParameterDoc(name = "sheet", description = "Spreadsheet object."),
                    @ParameterDoc(name = "rowIndex", description = "Line number of the sheet."),
                    @ParameterDoc(name = "colIndex", description = "Column number.")
            },
            returnDescription = "Cell representation object."
    )
    public Cell cell(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        return cell;
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets an object with data from a spreadsheet cell.",
            parameters = {
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number.")
            },
            returnDescription = "Cell data information."
    )
    public Values getCellData(int rowIndex, int colIndex) {
        return getCellData(sheet, rowIndex, colIndex);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets an object with data from a spreadsheet cell.",
            parameters = {
                    @ParameterDoc(name = "sheet", description = "Spreadsheet object."),
                    @ParameterDoc(name = "rowIndex", description = "Line number of the sheet."),
                    @ParameterDoc(name = "colIndex", description = "Column number.")
            },
            returnDescription = "Cell data information."
    )
    public Values getCellData(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return null;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            return null;
        }
        return getCellData(cell);
    }

    @MethodDoc(
            dependency = "create",
            description = "Gets an object with data from a spreadsheet cell.",
            parameters = @ParameterDoc(name = "cell", description = "Object that represents the cell."),
            returnDescription = "Cell data information."
    )
    public Values getCellData(Cell cell) {
        Values cellData = new Values();
        cellData.set("column", cell.getColumnIndex());
        cellData.set("row", cell.getRowIndex());
        cellData.set("address", cell.getAddress().formatAsString());
        if (cell.getCellType() == CellType.STRING) {
            cellData.set("type", "string");
            cellData.set("value", cell.getStringCellValue());
            cellData.set("richValue", cell.getRichStringCellValue());
        } else if (cell.getCellType() == CellType.NUMERIC) {
            cellData.set("type", "numeric");
            cellData.set("value", cell.getNumericCellValue());
            if (DateUtil.isCellDateFormatted(cell)) {
                try {
                    cellData.set("localDateTime", cell.getLocalDateTimeCellValue());
                    cellData.set("localDate", cell.getLocalDateTimeCellValue().toLocalDate());
                    cellData.set("localTime", cell.getLocalDateTimeCellValue().toLocalTime());
                    cellData.set("instant", cell.getDateCellValue().toInstant().atZone(java.time.ZoneId.systemDefault()));
                    cellData.set("date", cell.getDateCellValue());
                } catch (NullPointerException e) {
                    cellData.set("localDateTime", null);
                    cellData.set("localDate", null);
                    cellData.set("localTime", null);
                    cellData.set("instant", null);
                    cellData.set("date", null);
                }
            }
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            cellData.set("type", "boolean");
            cellData.set("value", cell.getBooleanCellValue());
        } else if (cell.getCellType() == CellType.BLANK) {
            cellData.set("type", "blank");
        } else if (cell.getCellType() == CellType.FORMULA) {
            cellData.set("type", "formula");
            cellData.set("formula", cell.getCellFormula());
            switch (cell.getCachedFormulaResultType()) {
                case NUMERIC:
                    cellData.set("value", cell.getNumericCellValue());
                    break;
                case STRING:
                    cellData.set("value", cell.getStringCellValue());
                    cellData.set("richValue", cell.getRichStringCellValue());
                    break;
            }
        } else if (cell.getCellType() == CellType.ERROR) {
            cellData.set("type", "error");
            cellData.set("value", cell.getErrorCellValue());
            try {
                cellData.set("code", FormulaError.forInt(cell.getErrorCellValue()).getString());
            } catch (Exception e) { }
        }
        return cellData;
    }

    @MethodDoc(
            dependency = "create",
            description = "Adds a data table to the spreadsheet.",
            parameters = {
                    @ParameterDoc(name = "config", description = "Configuration of the data table."),
                    @ParameterDoc(name = "data", description = "List of data to be inserted.")
            },
            returnDescription = "Reference of the position of the last cell with data entered."
    )
    public XLSPosition addDataTable(Map config, List data) {
        Values conf = new Values(config);
        Sheet sheet = this.sheet;
        if (conf.hasKey("sheet")) {
            sheet = (Sheet)config.get("sheet");
        }
        int rowIndex = conf.getInt("row");
        int colIndex = conf.getInt("col");
        boolean vertical = conf.getBoolean("vertical");
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), vertical);
    }

    @MethodDoc(
            dependency = "create",
            description = "Adds a data table to the spreadsheet.",
            parameters = {
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number."),
                    @ParameterDoc(name = "data", description = "List of data to be inserted.")
            },
            returnDescription = "Reference of the position of the last cell with data entered."
    )
    public XLSPosition addDataTable(int rowIndex, int colIndex, List data) {
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), false);
    }

    public XLSPosition addDataTable(int rowIndex, int colIndex, Values data) {
        return addDataTable(sheet, rowIndex, colIndex, data, false);
    }

    @MethodDoc(
            dependency = "create",
            description = "Adds a data table to the spreadsheet.",
            parameters = {
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number."),
                    @ParameterDoc(name = "data", description = "List of data to be inserted."),
                    @ParameterDoc(name = "vertical", description = "Insert data vertically.")
            },
            returnDescription = "Reference of the position of the last cell with data entered."
    )
    public XLSPosition addDataTable(int rowIndex, int colIndex, List data, boolean vertical) {
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), vertical);
    }

    
    public XLSPosition addDataTable(int rowIndex, int colIndex, Values data, boolean vertical) {
        return addDataTable(sheet, rowIndex, colIndex, data, vertical);
    }

    @MethodDoc(
            dependency = "create",
            description = "Adds a data table to the spreadsheet.",
            parameters = {
                    @ParameterDoc(name = "sheet", description = "Spreadsheet object."),
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number."),
                    @ParameterDoc(name = "data", description = "List of data to be inserted."),
                    @ParameterDoc(name = "vertical", description = "Insert the data vertically.")
            },
            returnDescription = "Reference of the position of the last cell with data entered."
    )
    public XLSPosition addDataTable(Sheet sheet, int rowIndex, int colIndex, List data) {
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), false);
    }

    public XLSPosition addDataTable(Sheet sheet, int rowIndex, int colIndex, Values data) {
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), false);
    }

    public XLSPosition addDataTable(Sheet sheet, int rowIndex, int colIndex, List data, boolean vertical) {
        return addDataTable(sheet, rowIndex, colIndex, new Values(data), vertical);
    }
    
    public XLSPosition addDataTable(Sheet sheet, int rowIndex, int colIndex, Values data, boolean vertical) {
        if (data.isList()) {
            int rowCount = rowIndex;
            int colCount = colIndex;
            if (vertical) {
                boolean endWithList = false;
                for (Values values : data.listOfValues()) {
                    if (values.isList()) {
                        XLSPosition position = addDataTable(sheet, rowIndex, colCount, values, vertical);
                        colCount = position.getCol();
                        endWithList = true;
                    } else {
                        setCellData(sheet, rowCount, colCount, values);
                        endWithList = false;
                    }
                    rowCount++;
                }
                if (!endWithList) {
                    colCount++;
                }
                return new XLSPosition(rowCount, colCount);
            } else {
                boolean endWithList = false;
                for (Values values : data.listOfValues()) {
                    if (values.isList()) {
                        XLSPosition position = addDataTable(sheet, rowCount, colIndex, values, vertical);
                        rowCount = position.getRow();
                        endWithList = true;
                    } else {
                        setCellData(sheet, rowCount, colCount, values);
                        endWithList = false;
                    }
                    colCount++;
                }
                if (!endWithList) {
                    rowCount++;
                }
                return new XLSPosition(rowCount, colCount);
            }
        }
        return null;
    }

    @MethodDoc(
            description = "Inserts data into a specific cell.",
            parameters = {
                    @ParameterDoc(name = "row", description = "Line number."),
                    @ParameterDoc(name = "col", description = "Column number."),
                    @ParameterDoc(name = "data", description = "Data to be inserted.")
            },
            returnDescription = "The current instance of the XLS resource."
    )
    public XLS setCellData(int row, int col, Map data) {
        return setCellData(cell(row, col), data);
    }

    public XLS setCellData(int row, int col, Values data) {
        return setCellData(cell(row, col), data);
    }

    @MethodDoc(
            description = "Inserts data into a specific cell in a spreadsheet.",
            parameters = {
                    @ParameterDoc(name = "sheet", description = "Spreadsheet object."),
                    @ParameterDoc(name = "row", description = "Line number."),
                    @ParameterDoc(name = "col", description = "Column number."),
                    @ParameterDoc(name = "data", description = "Data to be inserted.")
            },
            returnDescription = "The current instance of the XLS resource."
    )
    public XLS setCellData(Sheet sheet, int row, int col, Map data) {
        return setCellData(cell(sheet, row, col), data);
    }

    public XLS setCellData(Sheet sheet, int row, int col, Values data) {
        return setCellData(cell(sheet, row, col), data);
    }

    @MethodDoc(
            description = "Inserts data into a specific cell.",
            parameters = {
                    @ParameterDoc(name = "cell", description = "Cell object."),
                    @ParameterDoc(name = "data", description = "Data to be inserted.")
            },
            returnDescription = "The current instance of the XLS resource."
    )
    public XLS setCellData(Cell cell, Map data) {
        return setCellData(cell, new Values(data));
    }
    
    public XLS setCellData(Cell cell, Values values) {
        if (values.hasKey("value")) {
            Object val = values.get("value");
            if (val instanceof String) {
                cell.setCellValue(values.getString("value"));
            } else if (val instanceof Boolean) {
                cell.setCellValue(values.getBoolean("value"));
            } else if (val instanceof Byte
                    || val instanceof Short
                    || val instanceof Integer
                    || val instanceof Long
                    || val instanceof Float
                    || val instanceof Double) {
                cell.setCellValue(values.getDouble("value"));
            } else if (val instanceof java.sql.Timestamp) {
                cell.setCellValue(values.getSQLTimestamp("value").toLocalDateTime());
            } else if (val instanceof java.time.LocalDateTime) {
                cell.setCellValue(values.getLocalDateTime("value"));
            } else if (val instanceof java.time.LocalDate) {
                cell.setCellValue(values.getLocalDate("value"));
            } if (val instanceof Date || val instanceof java.sql.Date || val instanceof java.sql.Time
                || val instanceof java.time.Instant || val instanceof java.time.LocalTime) {
                cell.setCellValue(values.getDate("value"));
            } else if (val instanceof Calendar) {
                cell.setCellValue(values.getCalendar("value"));
            }
        }
        if (values.hasKey("type")) {
            String type = values.getString("type");
            CellType cellType = CellType._NONE;
            if (type.equalsIgnoreCase("string")) {
                cellType = cellType.STRING;
            } else if (type.equalsIgnoreCase("numeric")) {
                cellType = cellType.NUMERIC;
            } else if (type.equalsIgnoreCase("formula")) {
                cellType = cellType.FORMULA;
            } else if (type.equalsIgnoreCase("blank")) {
                cellType = cellType.BLANK;
            } else if (type.equalsIgnoreCase("boolean")) {
                cellType = cellType.BOOLEAN;
            } else if (type.equalsIgnoreCase("error")) {
                cellType = cellType.ERROR;
            }
            cell.setCellType(cellType);
        }
        if (values.hasKey("formula")) {
            cell.setCellFormula(values.getString("formula"));
        }
        if (values.hasKey("style")) {
            cell.setCellStyle((CellStyle) values.get("style"));
        }
        return this;
    }

    @MethodDoc(
            description = "Transforms the passed text to be a valid spreadsheet name while complying with Excel rules.",
            parameters = {
                    @ParameterDoc(name = "nameProposal", description = "Name that should be transformed."),
                    @ParameterDoc(name = "replaceChar", description = "Replacement character.")
            },
            returnDescription = "Valid name to be used as the name of the spreadsheet."
    )
    public String safeSheetName(String nameProposal, char replaceChar) {
        return WorkbookUtil.createSafeSheetName(nameProposal, replaceChar);
    }
    
    public String safeSheetName(String nameProposal) {
        return WorkbookUtil.createSafeSheetName(nameProposal);
    }

    @MethodDoc(
            description = "Checks whether the passed text is a valid spreadsheet name that complies with Excel rules.",
            parameters = @ParameterDoc(name = "nameProposal", description = "Name that must be validated."),
            returnDescription = "Whether it is valid to be used as a spreadsheet name."
    )
    public boolean validSheetName(String nameProposal) {
        try {
            WorkbookUtil.validateSheetName(nameProposal);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @MethodDoc(
            description = "Creates a new font style in the workbook.",
            returnDescription = "The new font style created."
    )
    public Font font() {
        return this.workbook.createFont();
    }

    @MethodDoc(
            description = "Creates a new cell style in the workbook.",
            returnDescription = "The new cell style created."
    )
    public CellStyle cellStyle() {
        return this.workbook.createCellStyle();
    }

    @MethodDoc(
            description = "Creates a new cell format in the workbook.",
            parameters = @ParameterDoc(name = "format", description = "Format pattern definition."),
            returnDescription = "Identifier code for the new format."
    )
    public short format(String format) {
        return this.workbook.getCreationHelper().createDataFormat().getFormat(format);
    }

    @MethodDoc(
            description = "Creates a new cell style with an associated format in the workbook.",
            parameters = @ParameterDoc(name = "format", description = "Format pattern definition."),
            returnDescription = "The new cell style created with the configured format."
    )
    public CellStyle cellStyleFormat(String format) {
        CellStyle cellStyle = cellStyle();
        cellStyle.setDataFormat(format(format));
        return cellStyle;
    }

    @MethodDoc(
            description = "Generates horizontal alignment.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Horizontal alignment type name, supports:<br/>"+
                            "<ul>"+
                            "<li>general</li>"+
                            "<li>left</li>"+
                            "<li>center</li>"+
                            "<li>right</li>"+
                            "<li>fill</li>"+
                            "<li>justify</li>"+
                            "<li>center-selection</li>"+
                            "<li>distributed</li>"+
                            "</ul>"
            ),
            returnDescription = "The horizontal alignment configured with the defined type."
    )
    public HorizontalAlignment horizontalAlignment(String value) {
        return HorizontalAlignment.valueOf(value.toUpperCase().replace("-", "_"));
    }

    @MethodDoc(
            description = "Generates vertical alignment.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Vertical alignment type name, supports:<br/>"+
                            "<ul>"+
                            "<li>top</li>"+
                            "<li>center</li>"+
                            "<li>bottom</li>"+
                            "<li>justify</li>"+
                            "<li>distributed</li>"+
                            "</ul>"
            ),
            returnDescription = "The vertical alignment configured with the defined type."
    )
    public VerticalAlignment verticalAlignment(String value) {
        return VerticalAlignment.valueOf(value.toUpperCase().replace("-", "_"));
    }

    @MethodDoc(
            description = "Generates the background fill pattern.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Fill pattern type, supports:<br/>"+
                            "<ul>"+
                            "<li>no-fill</li>"+
                            "<li>solid-foreground</li>"+
                            "<li>fine-dots</li>"+
                            "<li>alt-bars</li>"+
                            "<li>sparse-dots</li>"+
                            "<li>thick-horz-bands</li>"+
                            "<li>thick-vert-bands</li>"+
                            "<li>thick-backward-diag</li>"+
                            "<li>thick-forward-diag</li>"+
                            "<li>big-spots</li>"+
                            "<li>bricks</li>"+
                            "<li>thin-horz-bands</li>"+
                            "<li>thin-vert-bands</li>"+
                            "<li>thin-backward-diag</li>"+
                            "<li>thin-forward-diag</li>"+
                            "<li>squares</li>"+
                            "<li>diamonds</li>"+
                            "<li>less-dots</li>"+
                            "<li>least-dots</li>"+
                            "</ul>"
            ),
            returnDescription = "The fill pattern configured with the defined type."
    )
    public FillPatternType fillPattern(String value) {
        return FillPatternType.valueOf(value.toUpperCase().replace("-", "_"));
    }

    @MethodDoc(
            description = "Generates the outline style of the cell borders.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Name of the border style type, supports:<br/>"+
                            "<ul>"+
                            "<li>none</li>"+
                            "<li>thin</li>"+
                            "<li>medium</li>"+
                            "<li>dashed</li>"+
                            "<li>dotted</li>"+
                            "<li>thick</li>"+
                            "<li>double</li>"+
                            "<li>hair</li>"+
                            "<li>medium-dashed</li>"+
                            "<li>dash-dot</li>"+
                            "<li>medium-dash-dot</li>"+
                            "</ul>"
            ),
            returnDescription = "The border outline style configured with the defined type."
    )
    public BorderStyle borderStyle(String value) {
        return BorderStyle.valueOf(value.toUpperCase().replace("-", "_"));
    }

    @MethodDoc(
            description = "Generates the type of anchor.",
            parameters = @ParameterDoc(
                    name = "type",
                    description = "Anchor type name, supports:<br/>"+
                            "<ul>"+
                            "<li>move-and-resize</li>"+
                            "<li>dont-move-do-resize</li>"+
                            "<li>move-dont-resize</li>"+
                            "<li>dont-move-and-resize</li>"+
                            "</ul>"
            ),
            returnDescription = "The anchor type configured with the defined type."
    )
    public ClientAnchor.AnchorType anchorType(String value) {
        return ClientAnchor.AnchorType.valueOf(value.toUpperCase().replace("-", "_"));
    }

    @MethodDoc(
            description = "Generates the region address of the cell area.",
            parameters = {
                    @ParameterDoc(name = "firstRow", description = "First line number."),
                    @ParameterDoc(name = "lastRow", description = "Last line number."),
                    @ParameterDoc(name = "firstCol", description = "First column number."),
                    @ParameterDoc(name = "lastCol", description = "Last column number.")
            },
            returnDescription = "The cell area address reference."
    )
    public CellRangeAddress cellRangeAddress(int firstRow, int lastRow, int firstCol, int lastCol) {
        return new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);
    }

    @MethodDoc(
            description = "Performs the merging of cells in the region.",
            parameters = {
                    @ParameterDoc(name = "firstRow", description = "First line number."),
                    @ParameterDoc(name = "lastRow", description = "Last line number."),
                    @ParameterDoc(name = "firstCol", description = "First column number."),
                    @ParameterDoc(name = "lastCol", description = "Last column number.")
            },
            returnDescription = "The reference of the merged cell region."
    )
    public int mergedRegion(int firstRow, int lastRow, int firstCol, int lastCol) {
        return this.sheet.addMergedRegion(this.cellRangeAddress(firstRow, lastRow, firstCol, lastCol));
    }

    @MethodDoc(
            description = "Performs the merging of cells in the passed region in a specific worksheet.",
            parameters = {
                    @ParameterDoc(
                            name = "sheet",
                            description = "Spreadsheet in which the cells will be merged."
                    ),
                    @ParameterDoc(name = "firstRow", description = "First line number."),
                    @ParameterDoc(name = "lastRow", description = "Last line number."),
                    @ParameterDoc(name = "firstCol", description = "First column number."),
                    @ParameterDoc(name = "lastCol", description = "Last column number.")
            },
            returnDescription = "The reference of the merged cell region."
    )
    public int mergedRegion(Sheet sheet, int firstRow, int lastRow, int firstCol, int lastCol) {
        return sheet.addMergedRegion(this.cellRangeAddress(firstRow, lastRow, firstCol, lastCol));
    }

    @MethodDoc(
            description = "Generates the color code based on predefined names.",
            parameters = @ParameterDoc(
                    name = "color",
                    description = "Color name, supports:<br/>"+
                            "<ul>"+
                            "<li>black</li>"+
                            "<li>brown</li>"+
                            "<li>olive_green</li>"+
                            "<li>dark_green</li>"+
                            "<li>dark_teal</li>"+
                            "<li>dark_blue</li>"+
                            "<li>indigo</li>"+
                            "<li>grey_80_percent</li>"+
                            "<li>orange</li>"+
                            "<li>dark_yellow</li>"+
                            "<li>green</li>"+
                            "<li>teal</li>"+
                            "<li>blue</li>"+
                            "<li>blue_grey</li>"+
                            "<li>grey_50_percent</li>"+
                            "<li>red</li>"+
                            "<li>light_orange</li>"+
                            "<li>lime</li>"+
                            "<li>sea_green</li>"+
                            "<li>aqua</li>"+
                            "<li>light_blue</li>"+
                            "<li>violet</li>"+
                            "<li>grey_40_percent</li>"+
                            "<li>pink</li>"+
                            "<li>gold</li>"+
                            "<li>yellow</li>"+
                            "<li>bright_green</li>"+
                            "<li>turquoise</li>"+
                            "<li>dark_red</li>"+
                            "<li>sky_blue</li>"+
                            "<li>plum</li>"+
                            "<li>grey_25_percent</li>"+
                            "<li>rose</li>"+
                            "<li>light_yellow</li>"+
                            "<li>light_green</li>"+
                            "<li>light_turquoise</li>"+
                            "<li>pale_blue</li>"+
                            "<li>lavender</li>"+
                            "<li>white</li>"+
                            "<li>cornflower_blue</li>"+
                            "<li>lemon_chiffon</li>"+
                            "<li>maroon</li>"+
                            "<li>orchid</li>"+
                            "<li>coral</li>"+
                            "<li>royal_blue</li>"+
                            "<li>light_cornflower_blue</li>"+
                            "<li>tan</li>"+
                            "<li>automatic</li>"+
                            "</ul>"
            ),
            returnDescription = "The color reference."
    )
    public Object color(String color) {
        switch (workbook) {
            case null -> {
                throw new ErrorException(getProteu(), getHili(), "Color cannot be defined without a workbook.\n" +
                        "If your code is like this:\n" +
                        "\t_xls.color(\""+ color +"\")\n"+
                        "Instead, the code should look like this:\n" +
                        "\texcel = _xls.create()\n"+
                        "\texcel.color(\""+ color +"\")"
                );
            }
            case XSSFWorkbook s -> {
                if (color.startsWith("#")) {
                    return new XSSFColor(java.awt.Color.decode(color), null);
                }
                return IndexedColors.valueOf(color.toUpperCase().replace("-", "_")).getIndex();
            }
            case HSSFWorkbook s -> {
                if (color.startsWith("#")) {
                    java.awt.Color c = java.awt.Color.decode(color);
                    HSSFPalette palette = s.getCustomPalette();
                    return palette.findSimilarColor(c.getRed(), c.getGreen(), c.getBlue());
                }
                return HSSFColor.HSSFColorPredefined.valueOf(color.toUpperCase().replace("-", "_")).getIndex();
            }
            default -> {
            }
        }
        return null;
    }

    @MethodDoc(
            dependency = "create",
            description = "Sends the data of the final file to the client for download.",
            parameters = @ParameterDoc(name = "fileName", description = "Name of the file.")
    )
    public void output(String fileName) throws IOException {
        getProteu().setResponseHeaderNoCache();
        getProteu().setResponseHeaderDownloadFile(fileName);
        workbook.write(getProteu().getOutput());
    }

    @MethodDoc(
            dependency = "create",
            description = "Writes the data from the final file to the internal storage of the application.",
            parameters = @ParameterDoc(name = "storage", description = "Storage reference where the file will be saved.")
    )
    public void save(Storage storage) throws IOException {
        FileOutputStream fos = new FileOutputStream(FileSystemPath.absoluteFromStorage(getProteu(), storage));
        try {
            workbook.write(fos);
        } finally {
            fos.close();
        }
    }

    @MethodDoc(
            dependency = "create",
            description = "Writes the data of the final file.",
            parameters = @ParameterDoc(name = "file", description = "File that will be saved.")
    )
    public void save(File file) throws IOException {
        FileOutputStream fos = new FileOutputStream(file.fullPath());
        try {
            workbook.write(fos);
        } finally {
            fos.close();
        }
    }

    @MethodDoc(
            dependency = "create",
            description = "Writes the data from the final file to the output.",
            parameters = @ParameterDoc(name = "output", description = "Output where the file will be saved.")
    )
    public void save(OutputStream output) throws IOException {
        workbook.write(output);
    }

    @MethodDoc(
            dependency = "create",
            description = "Writes the data from the final file to the output.",
            parameters = @ParameterDoc(name = "output", description = "Output where the file will be saved.")
    )
    public void save(java.io.OutputStream output) throws IOException {
        workbook.write(output);
    }

    @MethodDoc(
            dependency = "create",
            description = "Inserts the image into the specified cell.",
            parameters = {
                    @ParameterDoc(
                            name = "storage",
                            description = "Storage reference associated with an image file."
                    ),
                    @ParameterDoc(name = "row", description = "Line number."),
                    @ParameterDoc(name = "column", description = "Column number.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(Storage storage, int row, int column) throws IOException {
        CreationHelper helper = workbook.getCreationHelper();
        ClientAnchor anchor = helper.createClientAnchor();
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
        anchor.setCol1(column);
        anchor.setRow1(row);
        return insertPicture(storage, anchor);
    }

    @MethodDoc(
            dependency = "create",
            description = "Inserts an image associated with the anchor.",
            parameters = {
                    @ParameterDoc(
                            name = "storage",
                            description = "Storage reference associated with an image file."
                    ),
                    @ParameterDoc(name = "anchor", description = "Anchor to associate the image.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(Storage storage, ClientAnchor anchor) throws IOException {
        return insertPicture(sheet, storage, anchor);
    }

    @MethodDoc(
            description = "Inserts an image associated with the anchor in a specific spreadsheet.",
            parameters = {
                    @ParameterDoc(
                            name = "sheet",
                            description = "Spreadsheet that will be used to insert the image."
                    ),
                    @ParameterDoc(
                            name = "storage",
                            description = "Storage reference associated with an image file."
                    ),
                    @ParameterDoc(name = "anchor", description = "Anchor to associate the image.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(Sheet sheet, Storage storage, ClientAnchor anchor) throws IOException {
        Drawing drawing = sheet.createDrawingPatriarch();
        
        int pictureIndex = workbook.addPicture(
                InputStream.readAllBytesFromFile(
                        FileSystemPath.absoluteFromStorage(getProteu(), storage)
                ), storage.isExtension("png") ? Workbook.PICTURE_TYPE_PNG : Workbook.PICTURE_TYPE_JPEG
        );

        Picture pict = drawing.createPicture(anchor, pictureIndex);
        return pict;
    }

    @MethodDoc(
            dependency = "create",
            description = "Inserts the image into the specified cell.",
            parameters = {
                    @ParameterDoc(name = "file", description = "Image file."),
                    @ParameterDoc(name = "row", description = "Line number."),
                    @ParameterDoc(name = "column", description = "Column number.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(File file, int row, int column) throws IOException {
        CreationHelper helper = workbook.getCreationHelper();
        ClientAnchor anchor = helper.createClientAnchor();
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
        anchor.setCol1(column);
        anchor.setRow1(row);
        return insertPicture(file, anchor);
    }

    @MethodDoc(
            dependency = "create",
            description = "Inserts an image associated with the anchor.",
            parameters = {
                    @ParameterDoc(name = "file", description = "Image file."),
                    @ParameterDoc(name = "anchor", description = "Anchor to associate the image.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(File file, ClientAnchor anchor) throws IOException {
        return insertPicture(sheet, file, anchor);
    }
    
    @MethodDoc(
            description = "Inserts an image associated with the anchor in a specific spreadsheet.",
            parameters = {
                    @ParameterDoc(
                            name = "sheet",
                            description = "Spreadsheet that will be used to insert the image."
                    ),
                    @ParameterDoc(name = "file", description = "Image file."),
                    @ParameterDoc(name = "anchor", description = "Anchor to associate the image.")
            },
            returnDescription = "The reference object of the inserted image."
    )
    public Picture insertPicture(Sheet sheet, File file, ClientAnchor anchor) throws IOException {
        Drawing drawing = sheet.createDrawingPatriarch();
        
        int pictureIndex = workbook.addPicture(
                file.bytes(), file.isExtension("png") ? Workbook.PICTURE_TYPE_PNG : Workbook.PICTURE_TYPE_JPEG
        );

        Picture pict = drawing.createPicture(anchor, pictureIndex);
        return pict;
    }

    @MethodDoc(
            description = "Gets the predefined unit types in Excel, useful for converting between pixels and points.",
            returnDescription = "The Apache POI class that helps you manipulate Excel units."
    )
    public Class<org.apache.poi.util.Units> units() {
        return org.apache.poi.util.Units.class;
    }

    @MethodDoc(
            description = "Gets the positioning object.",
            parameters = {
                    @ParameterDoc(name = "rowIndex", description = "Line number."),
                    @ParameterDoc(name = "colIndex", description = "Column number.")
            },
            returnDescription = "Position reference based on passed coordinates."
    )
    public XLSPosition position(int rowIndex, int colIndex) {
        return new XLSPosition(rowIndex, colIndex);
    }

    public Values read(Storage storage) throws IOException {
        return read(storage, "", -1, false);
    }

    public Values read(Storage storage, String password) throws IOException {
        return read(storage, password, -1, false);
    }

    @MethodDoc(
            description = "Reads an Excel file, obtains all data.",
            parameters = {
                    @ParameterDoc(name = "input", description = "Excel file reference."),
                    @ParameterDoc(
                            name = "hiddenSheets",
                            description = "It also processes hidden spreadsheets."
                    )
            },
            returnDescription = "Structure with all the data obtained by reading and processing the Excel files."
    )
    public Values read(Storage storage, boolean hiddenSheets) throws IOException {
        return read(storage, "", -1, hiddenSheets);
    }

    public Values read(Storage storage, String password, boolean hiddenSheets) throws IOException {
        return read(storage, password, -1, hiddenSheets);
    }

    @MethodDoc(
            description = "Reads an Excel file, obtains all data.",
            parameters = {
                    @ParameterDoc(name = "input", description = "Excel file reference."),
                    @ParameterDoc(name = "sheetNumber", description = "Spreadsheet number.")
            },
            returnDescription = "Structure with all the data obtained by reading and processing the Excel files."
    )
    public Values read(Storage storage, int sheetNumber) throws IOException {
        return read(storage, "", sheetNumber, true);
    }

    public Values read(Storage storage, String password, int sheetNumber) throws IOException {
        return read(storage, password, sheetNumber, true);
    }

    @MethodDoc(
            description = "Reads an Excel file, obtains all data.",
            parameters = {
                    @ParameterDoc(name = "input", description = "Excel file reference."),
                    @ParameterDoc(name = "sheetNumber", description = "Spreadsheet number."),
                    @ParameterDoc(
                            name = "hiddenSheets",
                            description = "It also processes hidden spreadsheets."
                    )
            },
            returnDescription = "Structure with all the data obtained by reading and processing the Excel files."
    )
    public Values read(Storage storage, int sheetNumber, boolean hiddenSheets) throws IOException {
        return read(storage, "", sheetNumber, hiddenSheets);
    }
    public Values read(Storage storage, String password, int sheetNumber, boolean hiddenSheets) throws IOException {
        try (FileInputStream in = new FileInputStream(FileSystemPath.absoluteFromStorage(getProteu(), storage))) {
            return read(in, password, sheetNumber, hiddenSheets);
        }
    }
    
    public Values read(File file) throws IOException {
        return read(file, "", -1, false);
    }

    public Values read(File file, String password) throws IOException {
        return read(file, password, -1, false);
    }
    
    public Values read(File file, int sheetNumber) throws IOException {
        return read(file, "", sheetNumber, false);
    }

    public Values read(File file, String password, int sheetNumber) throws IOException {
        return read(file, password, sheetNumber, false);
    }
    
    public Values read(File file, boolean hiddenSheets) throws IOException {
        return read(file, "", -1, hiddenSheets);
    }

    public Values read(File file, String password, boolean hiddenSheets) throws IOException {
        return read(file, password, -1, hiddenSheets);
    }
    
    public Values read(File file, int sheetNumber, boolean hiddenSheets) throws IOException {
        return read(file, "", sheetNumber, hiddenSheets);
    }

    public Values read(File file, String password, int sheetNumber, boolean hiddenSheets) throws IOException {
        try (java.io.InputStream in = file.inputStream()) {
            return read(in, password, sheetNumber, hiddenSheets);
        }
    }
    
    public Values read(java.io.InputStream in) throws IOException {
        return read(in, "", -1, false);
    }

    public Values read(java.io.InputStream in, String password) throws IOException {
        return read(in, password, -1, false);
    }
    
    public Values read(java.io.InputStream in, int sheetNumber) throws IOException {
        return read(in, "", sheetNumber, false);
    }

    public Values read(java.io.InputStream in, String password, int sheetNumber) throws IOException {
        return read(in, password, sheetNumber, false);
    }
    
    public Values read(java.io.InputStream in, boolean hiddenSheets) throws IOException {
        return read(in, "", -1, hiddenSheets);
    }

    public Values read(java.io.InputStream in, String password, boolean hiddenSheets) throws IOException {
        return read(in, password, -1, hiddenSheets);
    }
    
    public Values read(java.io.InputStream in, String password, int sheetNumber, boolean hiddenSheets) throws IOException {
        Workbook workbook = null;
        if (password == null || password.isEmpty()) {
            workbook = WorkbookFactory.create(in);
        } else {
            workbook = WorkbookFactory.create(in, password);
        }
        Values sheets = new Values();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            if (sheetNumber > -1 && sheetNumber != i) {
                continue;
            }
            if (!hiddenSheets && (workbook.isSheetHidden(i) || workbook.isSheetVeryHidden(i))) {
                continue;
            }
            Sheet datatypeSheet = workbook.getSheetAt(i);
            Values sheet = new Values();
            sheet.set("name", datatypeSheet.getSheetName());
            sheet.set("index", i);
            sheet.set("hidden", workbook.isSheetHidden(i));
            sheet.set("veryHidden", workbook.isSheetVeryHidden(i));
            Iterator<Row> iterator = datatypeSheet.iterator();
            Values rows = new Values();
            while (iterator.hasNext()) {
                Row currentRow = iterator.next();
                Iterator<Cell> cellIterator = currentRow.iterator();
                Values row = new Values().forceMap();
                Values columns = new Values().forceList();
                row.set("columns", columns);
                while (cellIterator.hasNext()) {
                    Cell currentCell = cellIterator.next();
                    row.set("row", currentCell.getRowIndex());
                    Values cell = getCellData(currentCell);
                    if (!cell.isEmpty()) {
                    	columns.add(cell);
                    }
                }
                if (!columns.isEmpty()) {
                	columns.sort((a, b) -> {
                        Values colA = (Values)a;
                        Values colB = (Values)b;
                        return colA.getInt("column") - colB.getInt("column");
                    });
                    rows.add(row);
                }
            }
            rows.sort((a, b) -> {
                Values rowA = (Values)a;
                Values rowB = (Values)b;
                return rowA.getInt("row") - rowB.getInt("row");
            });
            sheet.set("rows", rows);
            sheets.add(sheet);
        }
        return new Values().set("sheets", sheets);
    }
    
    @LibraryDoc(
            title = "XLSPosition",
            introduction = "Contains the reference of the position of a cell in the spreadsheet, with indication of the row and column of the position of the cell."
    )
    public class XLSPosition {
        public int row = 0;
        public int col = 0;

        public XLSPosition(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @MethodDoc(
                description = "The index number of the row related to the position.",
                returnDescription = "The index of the row."
        )
        public int row() {
            return row;
        }
        
        public int getRow() {
            return row;
        }

        @MethodDoc(
                description = "The index number of the column related to the position.",
                returnDescription = "The index of the column."
        )
        public int col() {
            return col;
        }

        public int getCol() {
            return col;
        }
    }
}
