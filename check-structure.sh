#!/bin/bash

echo "🔍 프로젝트 구조 확인 및 수정 스크립트"
echo "=========================================="

# 현재 디렉토리 확인
echo ""
echo "📂 현재 위치:"
pwd

# src/main/resources/templates 폴더 확인
echo ""
echo "📂 templates 폴더 확인:"
if [ -d "src/main/resources/templates" ]; then
    echo "✅ templates 폴더 존재"
    ls -la src/main/resources/templates/
else
    echo "❌ templates 폴더가 없습니다!"
    echo "생성 중..."
    mkdir -p src/main/resources/templates
fi

# HTML 파일 확인
echo ""
echo "📄 HTML 파일 확인:"
if [ -f "src/main/resources/templates/index.html" ]; then
    echo "✅ index.html 존재"
else
    echo "❌ index.html 없음"
fi

if [ -f "src/main/resources/templates/patient-detail.html" ]; then
    echo "✅ patient-detail.html 존재"
else
    echo "❌ patient-detail.html 없음"
fi

if [ -f "src/main/resources/templates/assessment-scores.html" ]; then
    echo "✅ assessment-scores.html 존재"
else
    echo "❌ assessment-scores.html 없음"
fi

# application.yml 확인
echo ""
echo "📄 application.yml 확인:"
if [ -f "src/main/resources/application.yml" ]; then
    echo "✅ application.yml 존재"
    cat src/main/resources/application.yml
else
    echo "❌ application.yml 없음"
fi

# build 디렉토리 확인
echo ""
echo "📦 빌드 파일 확인:"
if [ -d "build/resources/main/templates" ]; then
    echo "✅ 빌드된 templates 폴더 존재"
    ls -la build/resources/main/templates/
else
    echo "⚠️  빌드된 templates 폴더 없음 (정상일 수 있음)"
fi

echo ""
echo "=========================================="
echo "🎯 해결 방법:"
echo "1. Android Studio에서 'Build' → 'Rebuild Project' 실행"
echo "2. Gradle Tool Window에서 'Tasks' → 'build' → 'clean' 실행"
echo "3. Gradle Tool Window에서 'Tasks' → 'build' → 'build' 실행"
echo "4. 서버 재실행"
echo "=========================================="
