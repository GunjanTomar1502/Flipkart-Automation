package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.text.NumberFormat;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    //opening the flipkart page
    public static void openFlipkart(ChromeDriver driver){
        try {
        driver.get("http://www.flipkart.com");
        System.out.println("Opening Flipkart.....");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // searching for the product
    public static void searchProduct(ChromeDriver driver, String productName){
        WebElement searchBox = driver.findElement(By.xpath("//input[@type='text']"));
        searchBox.sendKeys(productName);
        searchBox.sendKeys(Keys.ENTER);
        System.out.println("Searching for product given .......");
    }

    // sorting the searched products based on "Popularity"
    public void sortResultsPopularity(ChromeDriver driver) throws InterruptedException {
        WebElement sortTitle = driver.findElement(By.xpath("//div[text()='Popularity']"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(sortTitle));
        sortTitle.click();
        System.out.println("Sorting list based on popularity......");
        Thread.sleep(3000);
        List<WebElement> ratings = driver.findElements(By.xpath("//span[contains(@id,'productRating')]/div[text()<=4.0]"));
        int count = ratings.size();
        System.out.println("The count of items is "+count+" with rating less than or equal to 4.");
    }

    //handling product titles and also discount on each 
    public void productTitlesandDiscounts(ChromeDriver driver) throws InterruptedException {
        List<WebElement> discountElem = driver.findElements(By.xpath("//div[@class='UkUFwK']//span"));
        Thread.sleep(2000);
        for(WebElement discount : discountElem){
            int discountDigit = Integer.parseInt(discount.getText().replaceAll("[^0-9]",""));
            if(discountDigit>17){
                String discountPercent = discount.getText();
                WebElement titleElem = discount.findElement(By.xpath("./ancestor::div[@class='yKfJKb row']//div[@class='KzDlHZ']"));
                String title = titleElem.getText();
                System.out.println("Product: "+title+" | Discount: "+discountPercent);
            } else {
                System.out.println("Skipped product as it is less than 17% discount or no discount is available.");
            }
        }
    }

    //method for printing url and title for products with highest review
    public void highestReviewProducts(ChromeDriver driver) throws InterruptedException{
        WebElement fourStar = driver.findElement(By.xpath("//div[contains(@class,'ewzVkT')][1]"));
        fourStar.click();
        Thread.sleep(2000);
        System.out.println("Clicked 4★ rating......");
        List<WebElement> reviewElements = driver.findElements(By.xpath("//span[@class='Wphh3N']"));
        Set<Integer> reviewElementSet = new HashSet<>();
        for(WebElement reviewElement : reviewElements){
            int review = Integer.parseInt(reviewElement.getText().replaceAll("[^0-9]",""));
            reviewElementSet.add(review);
        }
        List<Integer> userReviewList = new ArrayList<>(reviewElementSet);
        Collections.sort(userReviewList, Collections.reverseOrder());
        NumberFormat formatted = NumberFormat.getInstance(Locale.US);
        LinkedHashMap<String, String> userReviewMap = new LinkedHashMap<>();
        for(int i=0; i<5; i++){
            String userReviewCount = "("+formatted.format(userReviewList.get(i))+")";
            String title = driver.findElement(By.xpath("//span[@class='Wphh3N' and text()='"+userReviewCount+"']/../preceding-sibling::a[1]")).getText();
            String imageUrl = driver.findElement(By.xpath("//span[@class='Wphh3N' and text()='"+userReviewCount+"']/../preceding-sibling::a[2]//img")).getAttribute("src");
            String highestReviewDetails = String.valueOf(i+1)+". Review Count: "+userReviewCount+" Title: "+title;
            userReviewMap.put(highestReviewDetails, imageUrl);
        }
        for(Map.Entry<String, String> productDetails : userReviewMap.entrySet()){
            System.out.println(productDetails.getKey()+" Image url: "+productDetails.getValue());
        }
    }
    

}
