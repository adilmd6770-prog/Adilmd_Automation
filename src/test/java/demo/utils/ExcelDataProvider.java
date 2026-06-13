package demo.utils;

import java.io.File;
import org.testng.annotations.DataProvider;

public class ExcelDataProvider {

    @DataProvider(name = "searchTermsProvider")
    public Object[][] searchTermsProvider() {

        String excelPath =
                "src" + File.separator +
                "test" + File.separator +
                "resources" + File.separator +
                "data.xlsx";

        File file = new File(excelPath);

        if (!file.exists()) {
            System.out.println("Excel file not found. Using default data.");

            return new Object[][]{
                    {"Music"},
                    {"Movies"},
                    {"News"}
            };
        }

        try {
            Object[][] data = ExcelReaderUtil.readExcelData(excelPath);

            if (data == null || data.length == 0) {
                System.out.println("Excel empty. Using default data.");

                return new Object[][]{
                        {"Music"},
                        {"Movies"},
                        {"News"}
                };
            }

            return data;

        } catch (Exception e) {
            e.printStackTrace();

            return new Object[][]{
                    {"Music"},
                    {"Movies"},
                    {"News"}
            };
        }
    }
}