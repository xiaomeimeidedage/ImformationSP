const sharp = require('sharp');
const path = require('path');

const image1Path = 'C:\\Users\\Administrator\\Desktop\\微信图片_20260514143451_266_69.png';
const image2Path = 'C:\\Users\\Administrator\\Desktop\\微信图片_20260514143618_267_69.png';
const outputPath = 'C:\\Users\\Administrator\\Desktop\\合并后的图片.png';

async function mergeImages() {
  try {
    console.log('正在读取图片...');
    
    const img1 = sharp(image1Path);
    const img2 = sharp(image2Path);
    
    const metadata1 = await img1.metadata();
    const metadata2 = await img2.metadata();
    
    console.log(`图片1: ${metadata1.width}x${metadata1.height}`);
    console.log(`图片2: ${metadata2.width}x${metadata2.height}`);
    
    const targetWidth = Math.min(metadata1.width, metadata2.width);
    console.log(`统一宽度为: ${targetWidth}px`);
    
    const resizedImg1 = await img1.resize(targetWidth, null, { fit: 'inside' }).toBuffer();
    const resizedImg2 = await img2.resize(targetWidth, null, { fit: 'inside' }).toBuffer();
    
    const finalMeta1 = await sharp(resizedImg1).metadata();
    const finalMeta2 = await sharp(resizedImg2).metadata();
    
    const totalHeight = finalMeta1.height + finalMeta2.height;
    
    console.log(`最终合并尺寸: ${targetWidth}x${totalHeight}`);
    console.log('正在生成完美对齐的图片...');
    
    await sharp({
      create: {
        width: targetWidth,
        height: totalHeight,
        channels: 4,
        background: { r: 255, g: 255, b: 255, alpha: 1 }
      }
    })
      .composite([
        { input: resizedImg1, left: 0, top: 0 },
        { input: resizedImg2, left: 0, top: finalMeta1.height }
      ])
      .png()
      .toFile(outputPath);
    
    console.log('\n✅ 完美！');
    console.log(`合并后的图片已保存至: ${outputPath}`);
    console.log('两张图片宽度完全一致，已消除所有空白！');
    
  } catch (error) {
    console.error('❌ 出错了:', error.message);
  }
}

mergeImages();
