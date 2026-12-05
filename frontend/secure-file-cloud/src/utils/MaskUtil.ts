export function maskUtil(value: string, pre:number,net:number,cen:number): string {
    if(value.length <= pre + net) {
        return value
    }

    return value.substring(0,pre)+'*'.repeat(cen)+value.substring(value.length-net);
}