<?xml version="1.0" encoding="UTF-8"?>
<MobileElementEntity>
   <description>Opsi kategori dinamis berdasarkan parameter categoryName dari file CSV AUTO-03 (mendukung emoji prefix).</description>
   <name>Field_Category_Dynamic</name>
   <tag>AUTO-03</tag>
   <elementGuidId>10000004-0000-4000-8000-000000000001</elementGuidId>
   <selectorMethod>BASIC</selectorMethod>
   <useRalativeImagePath>false</useRalativeImagePath>
   <locator>//*[contains(@text,'${categoryName}')]</locator>
   <locatorStrategy>XPATH</locatorStrategy>
</MobileElementEntity>
