import SparkMD5 from 'spark-md5';

export function getFileHash(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
        const fileReader = new FileReader();
        const spark = new SparkMD5.ArrayBuffer();
        const hashSize = 4*1024*1024; // 4MB
        const hashSizeHalf = 2*1024*1024; // 2MB

        const fileSize = file.size;

        if(fileSize < hashSize){
            fileReader.readAsArrayBuffer(file);
        } else{
            const chunks=[];

            chunks.push(file.slice(0, hashSizeHalf));

            chunks.push(file.slice(fileSize - hashSizeHalf, fileSize));

            const blob = new Blob(chunks);

            fileReader.readAsArrayBuffer(blob);   //读取函数
        }

        fileReader.onload = (e) => {     //读取完成回调
            spark.append(e.target?.result as ArrayBuffer);

            const sizeBuf = new TextEncoder().encode(String(fileSize)).buffer;
            spark.append(sizeBuf);

            return resolve(spark.end());
        };

        fileReader.onerror = (e) => {
            reject(e);
        };
    })
}