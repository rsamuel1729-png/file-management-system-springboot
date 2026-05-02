#!/bin/bash

echo "================================================"
echo " Secure File Management System - Compilation"
echo "================================================"
echo ""

echo "Compiling Java files via Maven..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo ""
    echo "================================================"
    echo " Compilation Successful!"
    echo "================================================"
    echo ""
    echo "To run the application, execute: ./run.sh"
    echo ""
else
    echo ""
    echo "================================================"
    echo " Compilation Failed!"
    echo "================================================"
    echo "Please check the error messages above."
    echo ""
fi
