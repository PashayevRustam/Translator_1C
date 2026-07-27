package az.translator.mxl.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class MxlRow {

    private final Map<Integer, MxlCell> cells = new LinkedHashMap<>();

    public Map<Integer, MxlCell> getCells() {
        return cells;
    }

    public MxlCell getCell(int column) {
        return cells.get(column);
    }

    public String getValue(int column) {

        MxlCell cell = cells.get(column);

        if (cell == null) {
            return "";
        }

        return cell.getValue();
    }

    public void setValue(int column, String value) {

        MxlCell cell = cells.get(column);

        if (cell == null) {

            cell = new MxlCell();
            cell.setColumn(column);

            cells.put(column, cell);
        }

        cell.setValue(value);
        cell.setEmpty(value == null || value.isBlank());
    }

    public String getLocation() {
        return getValue(1);
    }

    public String getFormatted() {
        return getValue(2);
    }

    public String getRussian() {
        return getValue(3);
    }

    public String getAzerbaijani() {
        return getValue(4);
    }

    public String getEnglish() {
        return getValue(5);
    }

    public void setAzerbaijani(String value) {
        setValue(4, value);
    }

    @Override
    public String toString() {
        return getRussian();
    }

}