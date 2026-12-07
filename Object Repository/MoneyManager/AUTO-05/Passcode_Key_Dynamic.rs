<?xml version="1.0" encoding="UTF-8"?>
<MobileElementEntity>
   <description>Tombol angka dinamis pada layar Passcode Money Manager (verified: id/pad0..pad9).</description>
   <name>Passcode_Key_Dynamic</name>
   <tag>AUTO-05</tag>
   <elementGuidId>10000006-0000-4000-8000-000000000002</elementGuidId>
   <selectorMethod>BASIC</selectorMethod>
   <useRalativeImagePath>false</useRalativeImagePath>
   <locator>//*[@resource-id='com.realbyteapps.moneymanagerfree:id/pad${digit}' or @text='${digit}']</locator>
   <locatorStrategy>XPATH</locatorStrategy>
</MobileElementEntity>
